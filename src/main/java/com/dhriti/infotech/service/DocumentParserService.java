package com.dhriti.infotech.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@Service
public class DocumentParserService {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Uploaded file is empty");
            }

            String filename = file.getOriginalFilename();

            // ✅ FIX: handle .txt directly
            if (filename != null && filename.toLowerCase().endsWith(".txt")) {
                return new String(file.getBytes(), StandardCharsets.UTF_8).trim();
            }

            // ✅ Use Tika for PDF / DOC / etc.
            return tika.parseToString(file.getInputStream()).trim();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse document", e);
        }
    }
}
