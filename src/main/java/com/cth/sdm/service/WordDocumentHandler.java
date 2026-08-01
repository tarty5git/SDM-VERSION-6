package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class WordDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String extension) {
        return "docx".equalsIgnoreCase(extension);
    }

    @Override
    public void parse(InputStream is, Document document) throws Exception {
        try (XWPFDocument xdoc = new XWPFDocument(is)) {
            List<XWPFParagraph> paragraphs = xdoc.getParagraphs();
            StringBuilder currentSectionText = new StringBuilder();
            String currentSectionTitle = "General Information";
            int sectionCounter = 1;

            for (XWPFParagraph p : paragraphs) {
                String text = p.getText().trim();
                if (text.isEmpty()) {
                    continue;
                }

                // If paragraph is heading-like (all uppercase, or short and bold, or styled as heading)
                boolean isHeading = p.getStyleID() != null && p.getStyleID().toLowerCase().contains("heading");
                if (!isHeading && text.length() < 100 && (text.endsWith(":") || text.toLowerCase().startsWith("heading") || text.toLowerCase().startsWith("chapter"))) {
                    isHeading = true;
                }

                if (isHeading) {
                    if (currentSectionText.length() > 0) {
                        DocumentSection sec = new DocumentSection(currentSectionTitle, currentSectionText.toString(), sectionCounter++);
                        document.addSection(sec);
                        currentSectionText = new StringBuilder();
                    }
                    currentSectionTitle = text;
                } else {
                    currentSectionText.append(text).append("\n\n");
                }
            }

            // Add last section
            if (currentSectionText.length() > 0 || document.getSections().isEmpty()) {
                if (currentSectionText.length() == 0) {
                    currentSectionText.append("No readable paragraph content found.");
                }
                DocumentSection sec = new DocumentSection(currentSectionTitle, currentSectionText.toString(), sectionCounter);
                document.addSection(sec);
            }
        }
    }
}
