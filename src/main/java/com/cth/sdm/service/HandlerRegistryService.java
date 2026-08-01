package com.cth.sdm.service;

import com.cth.sdm.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HandlerRegistryService {

    private final List<DocumentHandler> registeredHandlers = new ArrayList<>();
    private final SystemConfigRepository systemConfigRepository;

    @Autowired
    public HandlerRegistryService(List<DocumentHandler> springHandlers, SystemConfigRepository systemConfigRepository) {
        this.registeredHandlers.addAll(springHandlers);
        this.systemConfigRepository = systemConfigRepository;
    }

    /**
     * Allows dynamically adding/increasing handlers programmatically.
     */
    public synchronized void registerHandler(DocumentHandler handler) {
        if (handler != null && !registeredHandlers.contains(handler)) {
            registeredHandlers.add(handler);
        }
    }

    public List<DocumentHandler> getAllRegisteredHandlers() {
        return Collections.unmodifiableList(registeredHandlers);
    }

    /**
     * Resolves matching handler for the given file extension, checking active configurations in database.
     */
    public Optional<DocumentHandler> getHandlerForExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return Optional.empty();
        }

        String cleanedExt = extension.toLowerCase().trim();

        // Check if this extension is in active_handlers system config (comma separated list)
        String activeHandlersStr = systemConfigRepository.findByConfigKey("active_handlers")
                .map(cfg -> cfg.getConfigValue().toLowerCase())
                .orElse("docx,xlsx,pptx,xml,txt");

        List<String> activeList = Arrays.asList(activeHandlersStr.split(","));
        if (!activeList.contains(cleanedExt) && !activeList.contains("*")) {
            return Optional.empty(); // Disallowed by current dynamic configuration
        }

        // Search registered handlers
        for (DocumentHandler handler : registeredHandlers) {
            if (handler.supports(cleanedExt)) {
                return Optional.of(handler);
            }
        }

        // Fallback fallback generic text parser if active
        if (activeList.contains("txt") || activeList.contains("*")) {
            for (DocumentHandler handler : registeredHandlers) {
                if (handler instanceof GenericTextDocumentHandler) {
                    return Optional.of(handler);
                }
            }
        }

        return Optional.empty();
    }
}
