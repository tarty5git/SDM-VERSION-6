package com.cth.sdm.service;

import com.cth.sdm.model.Document;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DocumentWatcherService {

    private final SystemConfigRepository systemConfigRepository;
    private final HandlerRegistryService handlerRegistryService;
    private final DocumentRepository documentRepository;

    @Autowired
    public DocumentWatcherService(SystemConfigRepository systemConfigRepository,
                                  HandlerRegistryService handlerRegistryService,
                                  DocumentRepository documentRepository) {
        this.systemConfigRepository = systemConfigRepository;
        this.handlerRegistryService = handlerRegistryService;
        this.documentRepository = documentRepository;
    }

    /**
     * Periodically runs to scan folder. Runs every 5 seconds.
     */
    @Scheduled(fixedRateString = "${document.watcher.rate:5000}")
    public void scanWatcherFolder() {
        String folderPath = systemConfigRepository.findByConfigKey("watcher_folder_path")
                .map(cfg -> cfg.getConfigValue())
                .orElse("uploads");

        File folder = new File(folderPath);
        if (!folder.exists()) {
            boolean created = folder.mkdirs();
            if (!created) {
                return;
            }
        }

        File[] files = folder.listFiles((dir, name) -> {
            File f = new File(dir, name);
            return f.isFile() && !name.startsWith(".");
        });

        if (files == null || files.length == 0) {
            return;
        }

        // Subfolder for processed files
        File processedDir = new File(folder, "processed");
        if (!processedDir.exists()) {
            processedDir.mkdirs();
        }

        for (File file : files) {
            try {
                processFile(file, processedDir);
            } catch (Exception e) {
                System.err.println("Failed to process automatic file: " + file.getName() + " - " + e.getMessage());
                // Rename file with error extension to avoid infinite retry loop
                file.renameTo(new File(file.getParent(), file.getName() + ".error"));
            }
        }
    }

    private void processFile(File file, File processedDir) throws Exception {
        String filename = file.getName();
        String extension = getFileExtension(filename);

        Optional<DocumentHandler> handlerOpt = handlerRegistryService.getHandlerForExtension(extension);
        if (handlerOpt.isEmpty()) {
            // No active handler, rename with .unsupported
            file.renameTo(new File(file.getParent(), file.getName() + ".unsupported"));
            return;
        }

        DocumentHandler handler = handlerOpt.get();

        // Detect SDLC phase based on keywords in the filename
        String phase = detectPhaseFromFilename(filename);

        // Fetch configured metadata defaults
        String defaultTitle = systemConfigRepository.findByConfigKey("default_doc_title").map(c -> c.getConfigValue()).orElse("SDLC Phase Deliverable");
        String defaultDesc = systemConfigRepository.findByConfigKey("default_doc_desc").map(c -> c.getConfigValue()).orElse("Auto-polled document");
        String defaultVersion = systemConfigRepository.findByConfigKey("default_doc_version").map(c -> c.getConfigValue()).orElse("V1.0.0");
        String defaultCode = systemConfigRepository.findByConfigKey("default_doc_code").map(c -> c.getConfigValue()).orElse("SDLC-AUTO");

        Document doc = new Document();
        doc.setFilename(filename);
        doc.setTitle(defaultTitle + ": " + filename);
        doc.setDescription(defaultDesc + " parsed using handler " + handler.getClass().getSimpleName());
        doc.setVersionNumber(defaultVersion);
        doc.setDocumentCode(defaultCode);
        doc.setPhase(phase);
        doc.setMakerUsername("system_poller");
        doc.setStatus("PENDING"); // Pending Checker approval
        doc.setCreatedAt(LocalDateTime.now());

        // Parse file stream
        try (FileInputStream fis = new FileInputStream(file)) {
            handler.parse(fis, doc);
        }

        // Save parsed document and sections
        documentRepository.save(doc);

        // Move to processed subfolder
        Path targetPath = processedDir.toPath().resolve(filename);
        Files.move(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
    }

    private String getFileExtension(String filename) {
        int lastIndex = filename.lastIndexOf('.');
        if (lastIndex == -1) return "";
        return filename.substring(lastIndex + 1);
    }

    private String detectPhaseFromFilename(String filename) {
        String lower = filename.toLowerCase();
        if (lower.contains("prioritisation") || lower.contains("priority")) {
            return "Prioritisation";
        } else if (lower.contains("preproject") || lower.contains("pre-project") || lower.contains("brd") || lower.contains("dpia")) {
            return "Prioritisation"; // As image shows Prioritisation and Pre-project grouped together or close
        } else if (lower.contains("analysis") || lower.contains("requirement") || lower.contains("spec")) {
            return "Analysis";
        } else if (lower.contains("design") || lower.contains("architecture") || lower.contains("mock")) {
            return "Analysis"; // Grouped under Analysis & Design
        } else if (lower.contains("development") || lower.contains("dev") || lower.contains("code") || lower.contains("source")) {
            return "Development";
        } else if (lower.contains("testing") || lower.contains("test") || lower.contains("sit") || lower.contains("uat") || lower.contains("vulnerability")) {
            return "Testing";
        } else if (lower.contains("deployment") || lower.contains("release") || lower.contains("ops") || lower.contains("implementation")) {
            return "Deployment";
        }
        // Fallback default
        return "Prioritisation";
    }
}
