package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import org.apache.poi.xslf.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class PowerPointDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String extension) {
        return "pptx".equalsIgnoreCase(extension);
    }

    @Override
    public void parse(InputStream is, Document document) throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow(is)) {
            List<XSLFSlide> slides = ppt.getSlides();
            int slideNum = 1;

            for (XSLFSlide slide : slides) {
                StringBuilder slideText = new StringBuilder();
                String slideTitle = "Slide " + slideNum;

                // Attempt to find slide title shape safely
                XSLFTextShape titleShape = null;
                try {
                    titleShape = slide.getPlaceholder(0);
                } catch (Exception e) {
                    // Slide layout does not contain placeholder 0
                }
                if (titleShape != null && titleShape.getText() != null) {
                    String titleText = titleShape.getText().trim();
                    if (!titleText.isEmpty()) {
                        slideTitle = titleText;
                    }
                }

                // Gather all text from shapes in the slide
                for (XSLFShape shape : slide.getShapes()) {
                    if (shape instanceof XSLFTextShape ts) {
                        String txt = ts.getText();
                        if (txt != null && !txt.trim().isEmpty() && !txt.trim().equals(slideTitle)) {
                            slideText.append(txt.trim()).append("\n");
                        }
                    }
                }

                if (slideText.length() == 0) {
                    slideText.append("[Visual slide content or empty slide text]");
                }

                DocumentSection sec = new DocumentSection(slideTitle, slideText.toString(), slideNum++);
                document.addSection(sec);
            }

            if (slides.isEmpty()) {
                DocumentSection sec = new DocumentSection("Empty Presentation", "No slides found.", 1);
                document.addSection(sec);
            }
        }
    }
}
