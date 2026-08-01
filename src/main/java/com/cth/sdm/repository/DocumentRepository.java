package com.cth.sdm.repository;

import com.cth.sdm.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByStatusOrderByCreatedAtDesc(String status);
    List<Document> findByPhaseAndStatusOrderByCreatedAtDesc(String phase, String status);
    List<Document> findByStatusAndPhaseOrderByCreatedAtDesc(String status, String phase);
}
