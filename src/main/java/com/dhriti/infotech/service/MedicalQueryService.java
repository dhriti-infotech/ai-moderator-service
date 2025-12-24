package com.dhriti.infotech.service;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicalQueryService {

    private final VectorSearchService searchService;
    private final ChatClient chatClient;

    public MedicalQueryService(VectorSearchService searchService,
                               @Qualifier("ollamaChatClient")ChatClient chatClient) {
        this.searchService = searchService;
        this.chatClient = chatClient;
    }

    public String ask(String question) {

        List<String> context = searchService.search(question);

        String promptText = """
        You are a medical record assistant.
        Use ONLY the provided records.
        If info is missing, say "Not found".

        Records:
        %s

        Question:
        %s
        """.formatted(String.join("\n", context), question);

        return chatClient
                .prompt(new Prompt(new UserMessage(promptText)))
                .call()
                .content();
    }
}
