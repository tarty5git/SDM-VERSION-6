package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Component
public class GenericTextDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String extension) {
        // Fallback handler
        return "txt".equalsIgnoreCase(extension) || "csv".equalsIgnoreCase(extension) || "md".equalsIgnoreCase(extension);
    }

    @Override
    public void parse(InputStream is, Document document) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            int lineCount = 0;
            int sectionCounter = 1;
            String sectionTitle = "Document Content";

            while ((line = reader.readLine()) != null) {
                lineCount++;
                sb.append(line).append("\n");

                // Break text into logical sections every 100 lines
                if (lineCount >= 100) {
                    DocumentSection sec = new DocumentSection(sectionTitle + " - Part " + sectionCounter, sb.toString(), sectionCounter++);
                    document.addSection(sec);
                    sb = new StringBuilder();
                    lineCount = 0;
                }
            }

            if (sb.length() > 0 || document.getSections().isEmpty()) {
                String title = sectionCounter > 1 ? sectionTitle + " - Part " + sectionCounter : sectionTitle;
                DocumentSection sec = new DocumentSection(title, sb.toString(), sectionCounter);
                document.addSection(sec);
            }
        }
    }
}
