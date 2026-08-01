package com.cth.sdm;

import com.cth.sdm.model.Document;
import com.cth.sdm.service.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.*;

public class DocumentHandlersTest {

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Test
    public void testWordDocumentHandler() throws Exception {
        WordDocumentHandler handler = new WordDocumentHandler();
        assertTrue(handler.supports("docx"));
        assertFalse(handler.supports("xlsx"));

        try (XWPFDocument doc = new XWPFDocument()) {
            doc.createParagraph().createRun().setText("Heading 1: Introductions");
            doc.createParagraph().createRun().setText("This is some sample text for the first chapter.");

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            doc.write(bos);

            Document document = new Document();
            handler.parse(new ByteArrayInputStream(bos.toByteArray()), document);

            assertFalse(document.getSections().isEmpty());
            assertEquals("Heading 1: Introductions", document.getSections().get(0).getSectionTitle());
            assertTrue(document.getSections().get(0).getSectionContent().contains("sample text"));
        }
    }

    @Test
    public void testExcelDocumentHandler() throws Exception {
        ExcelDocumentHandler handler = new ExcelDocumentHandler();
        assertTrue(handler.supports("xlsx"));

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            var sheet = wb.createSheet("RequirementsSpec");
            var row = sheet.createRow(0);
            row.createCell(0).setCellValue("Deliverable ID");
            row.createCell(1).setCellValue("Status");

            var row2 = sheet.createRow(1);
            row2.createCell(0).setCellValue("DEL-15507");
            row2.createCell(1).setCellValue("Draft");

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);

            Document document = new Document();
            handler.parse(new ByteArrayInputStream(bos.toByteArray()), document);

            assertFalse(document.getSections().isEmpty());
            assertEquals("Sheet: RequirementsSpec", document.getSections().get(0).getSectionTitle());
            assertTrue(document.getSections().get(0).getSectionContent().contains("DEL-15507"));
        }
    }

    @Test
    public void testPowerPointDocumentHandler() throws Exception {
        PowerPointDocumentHandler handler = new PowerPointDocumentHandler();
        assertTrue(handler.supports("pptx"));

        try (XMLSlideShow ppt = new XMLSlideShow()) {
            var slide = ppt.createSlide();
            var box = slide.createTextBox();
            var p = box.addNewTextParagraph();
            p.addNewTextRun().setText("Software Architecture Slide");

            var p2 = box.addNewTextParagraph();
            p2.addNewTextRun().setText("Layer 1: Controller Layer");

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ppt.write(bos);

            Document document = new Document();
            handler.parse(new ByteArrayInputStream(bos.toByteArray()), document);

            assertFalse(document.getSections().isEmpty());
            assertTrue(document.getSections().get(0).getSectionContent().contains("Controller Layer"));
        }
    }

    @Test
    public void testXmlDocumentHandler() throws Exception {
        XmlDocumentHandler handler = new XmlDocumentHandler();
        assertTrue(handler.supports("xml"));

        String xmlContent = "<system><config><key>watcher_path</key><value>uploads</value></config></system>";
        Document document = new Document();
        handler.parse(new ByteArrayInputStream(xmlContent.getBytes()), document);

        assertFalse(document.getSections().isEmpty());
        assertTrue(document.getSections().get(0).getSectionTitle().contains("system"));
        assertTrue(document.getSections().get(0).getSectionContent().contains("watcher_path"));
    }

    @Test
    public void testGenericTextHandler() throws Exception {
        GenericTextDocumentHandler handler = new GenericTextDocumentHandler();
        assertTrue(handler.supports("txt"));
        assertTrue(handler.supports("md"));

        String textContent = "Title: Sample Text Document\nSection: Ingestion\nThis is generic text fallback parsing.";
        Document document = new Document();
        handler.parse(new ByteArrayInputStream(textContent.getBytes()), document);

        assertFalse(document.getSections().isEmpty());
        assertTrue(document.getSections().get(0).getSectionContent().contains("generic text fallback"));
    }
}
