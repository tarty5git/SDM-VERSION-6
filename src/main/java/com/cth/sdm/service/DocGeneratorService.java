package com.cth.sdm.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xslf.usermodel.*;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocGeneratorService {

    // Record class for Excel items
    private static record SdlcDeliverable(String number, String phase, String id, String name) {}

    private final List<SdlcDeliverable> deliverables = List.of(
        new SdlcDeliverable("1", "Prioritisation", "N/A", "Project Deliverables Checklist"),
        new SdlcDeliverable("2", "Prioritisation", "N/A", "Capabilities Workshop Deck"),
        new SdlcDeliverable("3", "Prioritisation", "N/A", "Investment Proposal"),
        new SdlcDeliverable("4", "Prioritisation", "N/A", "High Level Solution"),
        new SdlcDeliverable("5", "Pre-project", "N/A", "Business Requirement Document (BRD)"),
        new SdlcDeliverable("6", "Pre-project", "N/A", "Privacy by Design Assessment Workbook"),
        new SdlcDeliverable("7", "Pre-project", "N/A", "Data Protection Impact Assessment (DPIA) questionnaire"),
        new SdlcDeliverable("8", "Pre-project", "N/A", "User Journey and Business Capabilities Matrix"),
        new SdlcDeliverable("9", "Pre-project", "15507", "Capability Scope"),
        new SdlcDeliverable("10", "Pre-project", "N/A", "Information Security Risk Assessment (ISRA) Report"),
        new SdlcDeliverable("11", "Pre-project", "N/A", "Infrastructure BOM"),
        new SdlcDeliverable("12", "Pre-project", "16513", "Project Resource Plan"),
        new SdlcDeliverable("13", "Pre-project", "N/A", "Business Case"),
        new SdlcDeliverable("14", "Pre-project", "N/A", "Application Security Test (AST) Reports (for DAST)"),
        new SdlcDeliverable("15", "Pre-project", "N/A", "Application Security Test (AST) Reports (ACS Container Scanning Report)"),
        new SdlcDeliverable("16", "Pre-project", "N/A", "Application Security Testing Tracker"),
        new SdlcDeliverable("17", "Pre-project", "N/A", "Test Strategy"),
        new SdlcDeliverable("18", "Analysis", "N/A", "Functional Specification"),
        new SdlcDeliverable("19", "Analysis", "N/A", "Data Conversion Spec"),
        new SdlcDeliverable("20", "Analysis", "N/A", "OAT / Operational Architecture Matrix"),
        new SdlcDeliverable("21", "Analysis", "N/A", "PDC Meeting Deck"),
        new SdlcDeliverable("22", "Analysis", "N/A", "Traceability Report"),
        new SdlcDeliverable("23", "Analysis", "5536", "PRQ (Production Readiness Assessment) Checklist"),
        new SdlcDeliverable("24", "Analysis", "N/A", "Source Code Review Section"),
        new SdlcDeliverable("25", "Design", "N/A", "Design Specs: System"),
        new SdlcDeliverable("26", "Design", "N/A", "Test Cases and Execution Report"),
        new SdlcDeliverable("27", "Development", "N/A", "Unit Test Execution Report"),
        new SdlcDeliverable("28", "Development", "N/A", "Code Quality Scanning Report"),
        new SdlcDeliverable("29", "Development", "6529", "Ops Commission Work Plan"),
        new SdlcDeliverable("30", "Testing", "6530", "Test and Defect Status Report"),
        new SdlcDeliverable("31", "Testing", "N/A", "Performance Test Status Report"),
        new SdlcDeliverable("32", "Testing", "N/A", "Performance Test Summary Report"),
        new SdlcDeliverable("33", "Testing", "N/A", "Statement of Acceptance (SIT)"),
        new SdlcDeliverable("34", "Testing", "N/A", "Statement of Acceptance (UAT)"),
        new SdlcDeliverable("35", "Testing", "N/A", "Penetration Plan"),
        new SdlcDeliverable("36", "Testing", "N/A", "Penetration Test Report"),
        new SdlcDeliverable("37", "Testing", "N/A", "Application Security Test (AST) Reports for SIT (Veracode - SAST & SCA)"),
        new SdlcDeliverable("38", "Testing", "N/A", "Application Security Test (AST) Reports for UAT"),
        new SdlcDeliverable("39", "Testing", "N/A", "Application Security Testing Tracker (UAT)"),
        new SdlcDeliverable("40", "Deployment", "5536", "Handover to Support/Operations/Maintenance (Privileged Ops and User Action Audit Log Report / PRQ)"),
        new SdlcDeliverable("41", "Deployment", "5538", "Release Notes"),
        new SdlcDeliverable("42", "Deployment", "N/A", "Declare list of all newly created ServiceNow Data Team"),
        new SdlcDeliverable("43", "Deployment", "N/A", "Warranty CRQ"),
        new SdlcDeliverable("44", "Deployment", "5539", "Vulnerability Assessment (VA) / PENT Report"),
        new SdlcDeliverable("45", "Deployment", "N/A", "TDR Plan"),
        new SdlcDeliverable("46", "Deployment", "5542", "C1 Implementation Plan"),
        new SdlcDeliverable("47", "Deployment", "N/A", "C1 Deliver Process Runbook"),
        new SdlcDeliverable("48", "Deployment", "5522", "PDC Meeting Deck (Post-Live)"),
        new SdlcDeliverable("49", "Deployment", "5543", "Post-Implementation Review (PIR) Report"),
        new SdlcDeliverable("50", "Deployment", "5544", "Post-Issue and Risk Log")
    );

    /**
     * Generates MS Word Walkthrough & Instructions Document
     */
    public byte[] generateWalkthroughDocx(String appName, String version, String release) throws IOException {
        try (XWPFDocument doc = new XWPFDocument()) {

            // Cover Page
            XWPFParagraph titlePara = doc.createParagraph();
            titlePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun r1 = titlePara.createRun();
            r1.setBold(true);
            r1.setFontSize(28);
            r1.setFontFamily("Calibri");
            r1.setText(appName);
            r1.addBreak();

            XWPFParagraph subPara = doc.createParagraph();
            subPara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun r2 = subPara.createRun();
            r2.setFontSize(16);
            r2.setFontFamily("Calibri");
            r2.setColor("555555");
            r2.setText("Walkthrough, Functional Specifications and Operation Manual");
            r2.addBreak();
            r2.setText("Version: " + version + " | " + release);
            r2.addBreak();
            r2.setText("Organization: com.cth.sdm package architecture");
            r2.addBreak();
            r2.addBreak();

            // Section 1: Intro
            XWPFParagraph h1 = doc.createParagraph();
            XWPFRun rh1 = h1.createRun();
            rh1.setBold(true);
            rh1.setFontSize(18);
            rh1.setText("1. Architectural Overview");

            XWPFParagraph p1 = doc.createParagraph();
            XWPFRun rp1 = p1.createRun();
            rp1.setFontSize(11);
            rp1.setText("The Software Development Document Environment is built with Java 21 on Spring Boot 3.2.5. It accepts deliverables for Excel, Word, PowerPoint, XML and fallback text and automatically maps them to the 5 key phases of software development: Prioritisation, Analysis, Development, Testing, and Deployment. The system utilizes a plugin/handler architecture, an automatic background directory watcher, simulated MFA/OTP (SMS and Email notifications), local database or LDAP login toggleable on the dashboard, password reset, lockout controls and password expiration.");

            // Section 2: Folder Watching and Configuration
            XWPFParagraph h2 = doc.createParagraph();
            XWPFRun rh2 = h2.createRun();
            rh2.setBold(true);
            rh2.setFontSize(18);
            rh2.setText("2. Automated Polling Setup and Extension");

            XWPFParagraph p2 = doc.createParagraph();
            XWPFRun rp2 = p2.createRun();
            rp2.setFontSize(11);
            rp2.setText("The DocumentWatcherService polls a configurable folder path on a scheduled basis (every 5 seconds by default). Active handlers are specified via the dynamic key 'active_handlers'. New document formats can be plugged in by creating a class implementing the com.cth.sdm.service.DocumentHandler interface, which automatically adds itself to the HandlerRegistryService.");

            // Section 3: Maker Checker Flow
            XWPFParagraph h3 = doc.createParagraph();
            XWPFRun rh3 = h3.createRun();
            rh3.setBold(true);
            rh3.setFontSize(18);
            rh3.setText("3. Maker-Checker Approval Controls");

            XWPFParagraph p3 = doc.createParagraph();
            XWPFRun rp3 = p3.createRun();
            rp3.setFontSize(11);
            rp3.setText("Any document uploaded either through the folder watcher or via the browser interface is placed in PENDING state. Only users logged in as CHECKER can approve or reject documents. Checker users can click preview to see full parsed contents before confirming approvals. Automated notification events simulating SMS and Email alerts are logged on both submission and verification.");

            // Section 4: Testing & Verification Matrix
            XWPFParagraph h4 = doc.createParagraph();
            XWPFRun rh4 = h4.createRun();
            rh4.setBold(true);
            rh4.setFontSize(18);
            rh4.setText("4. JUnit 5 Test Case Documentation");

            // Table of Tests
            XWPFTable table = doc.createTable(4, 3);

            // Header
            XWPFTableRow header = table.getRow(0);
            header.getCell(0).setText("Test Suite Class");
            header.getCell(1).setText("Test Objective");
            header.getCell(2).setText("Assertions Done");

            XWPFTableRow row1 = table.getRow(1);
            row1.getCell(0).setText("DocumentHandlersTest");
            row1.getCell(1).setText("Verifies parsing accuracy of Excel, Word, PPTX, and XML files.");
            row1.getCell(2).setText("Checks section titles, contents and display order generation.");

            XWPFTableRow row2 = table.getRow(2);
            row2.getCell(0).setText("UserServiceTest");
            row2.getCell(1).setText("Verifies registration, simulated OTP dispatch, lockouts and password expiration.");
            row2.getCell(2).setText("Asserts user locked status, matching secrets, and LDAP toggles.");

            XWPFTableRow row3 = table.getRow(3);
            row3.getCell(0).setText("MakerCheckerServiceTest");
            row3.getCell(1).setText("Validates maker submit flow, pending states, checker approve and reject events.");
            row3.getCell(2).setText("Asserts database updates from PENDING to APPROVED/REJECTED.");

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            doc.write(bos);
            return bos.toByteArray();
        }
    }

    /**
     * Generates MS Excel Functional Specification & Deliverables Matrix
     */
    public byte[] generateSpecsXlsx() throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {

            // Sheet 1: SDLC Deliverables (from images)
            Sheet s1 = wb.createSheet("SDLC Deliverables");
            Row r0 = s1.createRow(0);
            r0.createCell(0).setCellValue("Deliverable #");
            r0.createCell(1).setCellValue("Phase");
            r0.createCell(2).setCellValue("Document ID / Template ID");
            r0.createCell(3).setCellValue("Deliverable Name");
            r0.createCell(4).setCellValue("Assigned Priority");

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < 5; i++) {
                r0.getCell(i).setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (SdlcDeliverable item : deliverables) {
                Row row = s1.createRow(rowIdx++);
                row.createCell(0).setCellValue(item.number());
                row.createCell(1).setCellValue(item.phase());
                row.createCell(2).setCellValue(item.id());
                row.createCell(3).setCellValue(item.name());
                row.createCell(4).setCellValue(rowIdx % 3 == 0 ? "HIGH" : "MEDIUM");
            }

            for (int i = 0; i < 5; i++) {
                s1.autoSizeColumn(i);
            }

            // Sheet 2: JUnit Test Execution Plan
            Sheet s2 = wb.createSheet("JUnit Test Matrix");
            Row s2h = s2.createRow(0);
            s2h.createCell(0).setCellValue("Test Suite");
            s2h.createCell(1).setCellValue("Method Name");
            s2h.createCell(2).setCellValue("Objective");
            s2h.createCell(3).setCellValue("Sample Input");
            s2h.createCell(4).setCellValue("Expected Result");

            for (int i = 0; i < 5; i++) {
                s2h.getCell(i).setCellStyle(headerStyle);
            }

            String[][] tests = {
                {"DocumentHandlersTest", "testWordParser", "Verify docx parsing and split of sections", "Empty/Styled docx stream", "Successfully creates separate document sections with content"},
                {"DocumentHandlersTest", "testExcelParser", "Verify xlsx sheets mapped to tabs", "Multi-sheet spreadsheet", "Creates matching sections prefixed with Sheet Name"},
                {"DocumentHandlersTest", "testPowerPointParser", "Verify slide reading of text frames", "pptx with title/body slide", "Extracts titles and body text separately into sections"},
                {"DocumentHandlersTest", "testXmlParser", "Verify structured parsing and formatting", "nested xml string", "Pretty formats and splits tags into section content"},
                {"UserServiceTest", "testLockoutAfterThreeAttempts", "Account automatically locked out on 3 failed attempts", "Username + 3 incorrect passwords", "User locked=true, exception thrown"},
                {"UserServiceTest", "testPasswordExpiryCheck", "Forces expiration flag on past dates", "User with 31 days old pass", "User passwordExpired=true, reset required"},
                {"UserServiceTest", "testLdapAuthenticationToggle", "Validates password against LDAP mock when enabled", "Ldap flag enabled", "Passes for password or username123"},
                {"MakerCheckerServiceTest", "testMakerSubmitFlow", "Checks pending status and checker notifications", "Maker doc submit", "Adds PENDING document and logs simulated alerts"},
                {"MakerCheckerServiceTest", "testCheckerApprovalFlow", "Changes document to APPROVED", "Checker approvals click", "Document status APPROVED, date set"},
                {"MakerCheckerServiceTest", "testCheckerRejectionFlow", "Changes document to REJECTED with remarks", "Checker rejection click", "Document status REJECTED, displays remarks"}
            };

            int s2Idx = 1;
            for (String[] t : tests) {
                Row r = s2.createRow(s2Idx++);
                r.createCell(0).setCellValue(t[0]);
                r.createCell(1).setCellValue(t[1]);
                r.createCell(2).setCellValue(t[2]);
                r.createCell(3).setCellValue(t[3]);
                r.createCell(4).setCellValue(t[4]);
            }

            for (int i = 0; i < 5; i++) {
                s2.autoSizeColumn(i);
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    /**
     * Generates MS PowerPoint High-level Architectural Slide deck
     */
    public byte[] generatePresentationPptx(String appName, String version, String release) throws IOException {
        try (XMLSlideShow ppt = new XMLSlideShow()) {

            // Slide 1: Title
            XSLFSlide s1 = ppt.createSlide();
            XSLFTextBox titleBox = s1.createTextBox();
            titleBox.setAnchor(new java.awt.Rectangle(50, 100, 600, 150));
            XSLFTextParagraph tp1 = titleBox.addNewTextParagraph();
            XSLFTextRun tr1 = tp1.addNewTextRun();
            tr1.setText(appName);
            tr1.setFontSize(36.0);
            tr1.setBold(true);
            tr1.setFontColor(java.awt.Color.BLUE);

            XSLFTextParagraph tp2 = titleBox.addNewTextParagraph();
            XSLFTextRun tr2 = tp2.addNewTextRun();
            tr2.setText("Product Walkthrough & Architecture Specification");
            tr2.setFontSize(20.0);
            tr2.setFontColor(java.awt.Color.GRAY);

            XSLFTextBox footerBox = s1.createTextBox();
            footerBox.setAnchor(new java.awt.Rectangle(50, 400, 600, 50));
            XSLFTextParagraph ftp = footerBox.addNewTextParagraph();
            XSLFTextRun ftr = ftp.addNewTextRun();
            ftr.setText("Version: " + version + " | Release: " + release + " | Java 21 Stack");
            ftr.setFontSize(12.0);

            // Slide 2: High Level Architecture Overview
            XSLFSlide s2 = ppt.createSlide();
            XSLFTextBox s2Title = s2.createTextBox();
            s2Title.setAnchor(new java.awt.Rectangle(50, 30, 600, 50));
            XSLFTextParagraph s2tp = s2Title.addNewTextParagraph();
            XSLFTextRun s2tr = s2tp.addNewTextRun();
            s2tr.setText("1. High Level Architecture Diagram");
            s2tr.setFontSize(24.0);
            s2tr.setBold(true);

            XSLFTextBox s2Body = s2.createTextBox();
            s2Body.setAnchor(new java.awt.Rectangle(50, 100, 600, 300));
            String[] archLines = {
                "• Directory Watcher Service (Scheduled Background Thread) -> Monitors 'uploads/'",
                "• Document Handler Registry -> Directs .docx, .xlsx, .pptx, .xml, .txt to matching Parsers",
                "• Spring Security Authentication -> Toggleable local DB vs simulated LDAP Server",
                "• Account Maintenance -> User Lock (3 failures), Password Reset & Expiry, SMS/Email OTP",
                "• Maker-Checker State Flow -> Maker Submits -> Checker Reviews Contents -> Dynamic approval",
                "• DocGenerator Service -> Uses Apache POI for dynamic doc exports on demand",
                "• Database Abstraction -> Clean JPA/Hibernate mappings for H2, Postgres, SQL Server, Oracle"
            };
            for (String line : archLines) {
                XSLFTextParagraph p = s2Body.addNewTextParagraph();
                XSLFTextRun r = p.addNewTextRun();
                r.setText(line);
                r.setFontSize(14.0);
            }

            // Slide 3: Maker-Checker Flow Detail
            XSLFSlide s3 = ppt.createSlide();
            XSLFTextBox s3Title = s3.createTextBox();
            s3Title.setAnchor(new java.awt.Rectangle(50, 30, 600, 50));
            XSLFTextParagraph s3tp = s3Title.addNewTextParagraph();
            XSLFTextRun s3tr = s3tp.addNewTextRun();
            s3tr.setText("2. Maker-Checker Process Flow");
            s3tr.setFontSize(24.0);
            s3tr.setBold(true);

            XSLFTextBox s3Body = s3.createTextBox();
            s3Body.setAnchor(new java.awt.Rectangle(50, 100, 600, 300));
            String[] mclines = {
                "1. Document is dropped in 'uploads/' or uploaded on the UI by a MAKER user.",
                "2. Background poller automatically reads & parses the file, setting phase and code.",
                "3. Document is added in PENDING state; simulated Email & SMS alerts sent to CHECKERs.",
                "4. CHECKER logs in, views the detailed chapters/sheets in the web frame.",
                "5. CHECKER can either Approve (adds approved_at, status APPROVED) or Reject (remarks saved).",
                "6. Approved documents are archived in the select dropdown and viewable by SDLC phases."
            };
            for (String line : mclines) {
                XSLFTextParagraph p = s3Body.addNewTextParagraph();
                XSLFTextRun r = p.addNewTextRun();
                r.setText(line);
                r.setFontSize(14.0);
            }

            // Slide 4: Testing Coverage
            XSLFSlide s4 = ppt.createSlide();
            XSLFTextBox s4Title = s4.createTextBox();
            s4Title.setAnchor(new java.awt.Rectangle(50, 30, 600, 50));
            XSLFTextParagraph s4tp = s4Title.addNewTextParagraph();
            XSLFTextRun s4tr = s4tp.addNewTextRun();
            s4tr.setText("3. JUnit 5 Robust Testing Coverage");
            s4tr.setFontSize(24.0);
            s4tr.setBold(true);

            XSLFTextBox s4Body = s4.createTextBox();
            s4Body.setAnchor(new java.awt.Rectangle(50, 100, 600, 300));
            String[] tlines = {
                "✔ Word Document Handler Test: Split of paragraphs & headings into custom sections.",
                "✔ Excel Spreadsheet Handler Test: Sheet name grids loaded into searchable tabs.",
                "✔ PowerPoint Slide Presentation Test: Text shape concatenation & indexing.",
                "✔ XML Pretty Parser Test: Structure checks and root element tags.",
                "✔ User Authentication Lockout Test: Account locks after exactly 3 failed passwords.",
                "✔ Password Expiry Verification: PasswordExpired set true if LocalDateTime.now() has passed expiry.",
                "✔ Local vs LDAP Switch Verification: Validates dynamically against the active mode.",
                "✔ Maker Checker Flow Integration Test: Verifies state changes and notification log actions."
            };
            for (String line : tlines) {
                XSLFTextParagraph p = s4Body.addNewTextParagraph();
                XSLFTextRun r = p.addNewTextRun();
                r.setText(line);
                r.setFontSize(14.0);
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ppt.write(bos);
            return bos.toByteArray();
        }
    }
}
