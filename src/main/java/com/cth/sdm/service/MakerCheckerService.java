package com.cth.sdm.service;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MakerCheckerService {

    private final DocumentRepository documentRepository;
    private final AppUserRepository userRepository;

    @Autowired
    public MakerCheckerService(DocumentRepository documentRepository, AppUserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Submit a document (maker creates/submits it)
     */
    public Document submitDocument(Document doc, String makerUsername) {
        doc.setMakerUsername(makerUsername);
        doc.setStatus("PENDING");
        doc.setCreatedAt(LocalDateTime.now());

        Document saved = documentRepository.save(doc);

        // Notify checkers via simulated SMS/Email
        notifyCheckers(saved);

        return saved;
    }

    /**
     * Approve document (Checker approves it)
     */
    public Document approveDocument(Long documentId, String checkerUsername, String remarks) {
        Optional<Document> opt = documentRepository.findById(documentId);
        if (opt.isPresent()) {
            Document doc = opt.get();
            if ("PENDING".equals(doc.getStatus())) {
                doc.setStatus("APPROVED");
                doc.setCheckerUsername(checkerUsername);
                doc.setCheckerRemarks(remarks);
                doc.setApprovedAt(LocalDateTime.now());
                return documentRepository.save(doc);
            }
        }
        return null;
    }

    /**
     * Reject document (Checker rejects it)
     */
    public Document rejectDocument(Long documentId, String checkerUsername, String remarks) {
        Optional<Document> opt = documentRepository.findById(documentId);
        if (opt.isPresent()) {
            Document doc = opt.get();
            if ("PENDING".equals(doc.getStatus())) {
                doc.setStatus("REJECTED");
                doc.setCheckerUsername(checkerUsername);
                doc.setCheckerRemarks(remarks);
                doc.setApprovedAt(null);
                return documentRepository.save(doc);
            }
        }
        return null;
    }

    private void notifyCheckers(Document doc) {
        // Find all Checkers
        List<AppUser> allUsers = userRepository.findAll();
        List<AppUser> checkers = allUsers.stream()
                .filter(u -> "CHECKER".equalsIgnoreCase(u.getRole()))
                .toList();

        System.out.println("=================================================");
        System.out.println("[NOTIFY EVENT] New SDLC Document submitted!");
        System.out.println("Title: " + doc.getTitle());
        System.out.println("Phase: " + doc.getPhase());
        System.out.println("Maker: " + doc.getMakerUsername());
        System.out.println("Checkers count to notify: " + checkers.size());

        for (AppUser checker : checkers) {
            if (checker.getEmail() != null) {
                System.out.println("  [EMAIL] Sent to Approver '" + checker.getUsername() + "' (" + checker.getEmail() + ") -> A document is waiting for your approval. Please log in to approve/reject.");
            }
            if (checker.getPhone() != null) {
                System.out.println("  [SMS] Sent to Approver '" + checker.getUsername() + "' (" + checker.getPhone() + ") -> Pending Approval: " + doc.getTitle() + " under phase " + doc.getPhase());
            }
        }
        System.out.println("=================================================");
    }
}
