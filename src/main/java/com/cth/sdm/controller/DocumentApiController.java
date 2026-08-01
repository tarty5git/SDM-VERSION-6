package com.cth.sdm.controller;

import com.cth.sdm.model.Document;
import com.cth.sdm.model.SystemConfig;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.HandlerRegistryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "SDM Document & Configurations API", description = "REST endpoints for managing documents and settings")
public class DocumentApiController {

    private final DocumentRepository documentRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final HandlerRegistryService handlerRegistryService;

    @Autowired
    public DocumentApiController(DocumentRepository documentRepository,
                                 SystemConfigRepository systemConfigRepository,
                                 HandlerRegistryService handlerRegistryService) {
        this.documentRepository = documentRepository;
        this.systemConfigRepository = systemConfigRepository;
        this.handlerRegistryService = handlerRegistryService;
    }

    @GetMapping("/documents")
    @Operation(summary = "Get list of all documents", description = "Retrieve all parsed documents with statuses and sections")
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @GetMapping("/documents/phase/{phase}")
    @Operation(summary = "Get documents by SDLC phase", description = "Filters approved documents based on software development life cycle phase")
    public List<Document> getDocumentsByPhase(
            @Parameter(description = "Phase name (Prioritisation, Analysis, Development, Testing, Deployment)")
            @PathVariable String phase) {
        return documentRepository.findByPhaseAndStatusOrderByCreatedAtDesc(phase, "APPROVED");
    }

    @GetMapping("/config")
    @Operation(summary = "Get all system configuration parameters")
    public List<SystemConfig> getConfigs() {
        return systemConfigRepository.findAll();
    }

    @PutMapping("/config/{key}")
    @Operation(summary = "Update a configuration parameter", description = "Allows updates to folder paths, application names, versions, etc.")
    public ResponseEntity<String> updateConfig(@PathVariable String key, @RequestBody String value) {
        return systemConfigRepository.findByConfigKey(key)
                .map(cfg -> {
                    cfg.setConfigValue(value);
                    systemConfigRepository.save(cfg);
                    return ResponseEntity.ok("Updated config " + key + " successfully.");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/handlers")
    @Operation(summary = "List active document handlers", description = "Lists all registered document parsers and their status")
    public List<String> listHandlers() {
        return handlerRegistryService.getAllRegisteredHandlers().stream()
                .map(h -> h.getClass().getSimpleName() + " (Active)")
                .toList();
    }
}
