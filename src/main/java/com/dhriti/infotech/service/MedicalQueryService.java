package com.dhriti.infotech.service;
import com.dhriti.infotech.repository.PatientRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class MedicalQueryService {

    private final VectorSearchService searchService;
    private final ChatClient chatClient;
    private final PatientRepository patientRepository;

    public MedicalQueryService(
            VectorSearchService searchService,
            ChatClient chatClient,
            PatientRepository patientRepository
    ) {
        this.searchService = searchService;
        this.chatClient = chatClient;
        this.patientRepository = patientRepository;
    }

    public String askPatientAware(String patientCode, String question) {

        UUID patientId = patientRepository
                .findByPatientCode(patientCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found"))
                .getId();


        List<String> context =
                searchService.search(patientId, question);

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
