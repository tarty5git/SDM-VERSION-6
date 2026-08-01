package com.cth.sdm;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.service.MakerCheckerService;
import com.cth.sdm.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class MakerCheckerServiceTest {

    @Autowired
    private MakerCheckerService makerCheckerService;

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private AppUserRepository userRepository;

    @BeforeEach
    public void setup() {
        documentRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    public void testMakerSubmitAndCheckerApprovalFlow() {
        // Create Checker to receive simulated alerts
        userService.registerUser("checker1", "password", "CHECKER", "checker@cth.com", "+1234");

        // Prepare document draft
        Document doc = new Document();
        doc.setFilename("specs.xlsx");
        doc.setTitle("Requirements Phase Specifications");
        doc.setDescription("Functional specs table list of deliverables.");
        doc.setVersionNumber("V1.0.0");
        doc.setDocumentCode("SDLC-BRD-5536");
        doc.setPhase("Analysis");
        doc.addSection(new DocumentSection("Chapter 1: Deliverables", "Deliverable list data content", 1));

        // Submit via MakerCheckerService
        Document submitted = makerCheckerService.submitDocument(doc, "maker1");
        assertNotNull(submitted.getId());
        assertEquals("PENDING", submitted.getStatus());
        assertEquals("maker1", submitted.getMakerUsername());

        // Approved by Checker
        Document approved = makerCheckerService.approveDocument(submitted.getId(), "checker1", "All requirements look complete. Approved.");
        assertNotNull(approved);
        assertEquals("APPROVED", approved.getStatus());
        assertEquals("checker1", approved.getCheckerUsername());
        assertEquals("All requirements look complete. Approved.", approved.getCheckerRemarks());
        assertNotNull(approved.getApprovedAt());
    }

    @Test
    public void testMakerSubmitAndCheckerRejectionFlow() {
        userService.registerUser("checker2", "password", "CHECKER", "checker2@cth.com", "+5678");

        Document doc = new Document();
        doc.setFilename("code_review.txt");
        doc.setTitle("Source Code Review Document");
        doc.setDescription("Review of the main packages and spring configuration.");
        doc.setVersionNumber("V1.0.0");
        doc.setDocumentCode("SDLC-DEV-1234");
        doc.setPhase("Development");
        doc.addSection(new DocumentSection("Main Findings", "No high vulnerabilities found.", 1));

        Document submitted = makerCheckerService.submitDocument(doc, "maker1");
        assertEquals("PENDING", submitted.getStatus());

        // Reject by Checker
        Document rejected = makerCheckerService.rejectDocument(submitted.getId(), "checker2", "Please add JUnit test verification details.");
        assertNotNull(rejected);
        assertEquals("REJECTED", rejected.getStatus());
        assertEquals("checker2", rejected.getCheckerUsername());
        assertEquals("Please add JUnit test verification details.", rejected.getCheckerRemarks());
        assertNull(rejected.getApprovedAt());
    }
}
