package com.cth.sdm.controller;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.Document;
import com.cth.sdm.model.DocumentSection;
import com.cth.sdm.model.SystemConfig;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.DocumentRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.DocGeneratorService;
import com.cth.sdm.service.HandlerRegistryService;
import com.cth.sdm.service.MakerCheckerService;
import com.cth.sdm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class DashboardController {

    private final SystemConfigRepository configRepository;
    private final DocumentRepository documentRepository;
    private final AppUserRepository userRepository;
    private final MakerCheckerService makerCheckerService;
    private final UserService userService;
    private final HandlerRegistryService handlerRegistryService;
    private final DocGeneratorService docGeneratorService;

    @Autowired
    public DashboardController(SystemConfigRepository configRepository,
                               DocumentRepository documentRepository,
                               AppUserRepository userRepository,
                               MakerCheckerService makerCheckerService,
                               UserService userService,
                               HandlerRegistryService handlerRegistryService,
                               DocGeneratorService docGeneratorService) {
        this.configRepository = configRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.makerCheckerService = makerCheckerService;
        this.userService = userService;
        this.handlerRegistryService = handlerRegistryService;
        this.docGeneratorService = docGeneratorService;
    }

    private Map<String, String> getSysConfigMap() {
        Map<String, String> configs = new HashMap<>();
        configRepository.findAll().forEach(cfg -> configs.put(cfg.getConfigKey(), cfg.getConfigValue()));
        return configs;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        AppUser user = userRepository.findByUsername(username).orElse(null);
        model.addAttribute("currentUser", user);

        // Standard System configuration properties
        Map<String, String> configMap = getSysConfigMap();
        model.addAttribute("appName", configMap.getOrDefault("app_name", "Software Development Document Environment"));
        model.addAttribute("appVersion", configMap.getOrDefault("version", "3.1.2"));
        model.addAttribute("appRelease", configMap.getOrDefault("release", "Release 2026.1"));
        model.addAttribute("watcherPath", configMap.getOrDefault("watcher_folder_path", "uploads"));
        model.addAttribute("ldapEnabled", Boolean.parseBoolean(configMap.getOrDefault("ldap_enabled", "false")));
        model.addAttribute("activeHandlers", configMap.getOrDefault("active_handlers", "docx,xlsx,pptx,xml,txt"));

        // Documents grouped by SDLC phases
        List<Document> allApproved = documentRepository.findByStatusOrderByCreatedAtDesc("APPROVED");

        Map<String, List<Document>> phasesMap = new LinkedHashMap<>();
        phasesMap.put("Prioritisation", new ArrayList<>());
        phasesMap.put("Analysis", new ArrayList<>());
        phasesMap.put("Development", new ArrayList<>());
        phasesMap.put("Testing", new ArrayList<>());
        phasesMap.put("Deployment", new ArrayList<>());

        for (Document doc : allApproved) {
            String phase = doc.getPhase();
            if (phasesMap.containsKey(phase)) {
                phasesMap.get(phase).add(doc);
            } else {
                phasesMap.computeIfAbsent("Prioritisation", k -> new ArrayList<>()).add(doc);
            }
        }
        model.addAttribute("phasesMap", phasesMap);

        // Fetch all pending documents for Checker view
        List<Document> pendingDocs = documentRepository.findByStatusOrderByCreatedAtDesc("PENDING");
        model.addAttribute("pendingDocs", pendingDocs);

        // All processed documents for Selection drop-down
        model.addAttribute("allApprovedDocs", allApproved);

        // Users for admin user maintenance section
        model.addAttribute("usersList", userRepository.findAll());

        return "dashboard";
    }

    @PostMapping("/dashboard/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file,
                                   @RequestParam("phase") String phase,
                                   @RequestParam(value = "title", required = false) String title,
                                   @RequestParam(value = "description", required = false) String description,
                                   @RequestParam(value = "version", required = false) String version,
                                   @RequestParam(value = "code", required = false) String code,
                                   Model model, Authentication authentication) {

        if (file.isEmpty()) {
            model.addAttribute("uploadError", "Failed to upload empty file.");
            return "redirect:/dashboard";
        }

        String filename = file.getOriginalFilename();
        int lastIndex = filename.lastIndexOf('.');
        String ext = (lastIndex == -1) ? "" : filename.substring(lastIndex + 1);

        var handlerOpt = handlerRegistryService.getHandlerForExtension(ext);
        if (handlerOpt.isEmpty()) {
            model.addAttribute("uploadError", "File extension '" + ext + "' is not supported or active.");
            return "redirect:/dashboard";
        }

        try {
            Document doc = new Document();
            doc.setFilename(filename);
            doc.setTitle((title != null && !title.trim().isEmpty()) ? title : file.getOriginalFilename());
            doc.setDescription((description != null) ? description : "Manual document upload via application handler.");
            doc.setVersionNumber((version != null && !version.trim().isEmpty()) ? version : "V1.0.0");
            doc.setDocumentCode((code != null && !code.trim().isEmpty()) ? code : "SDLC-MANUAL");
            doc.setPhase(phase);

            try (InputStream is = file.getInputStream()) {
                handlerOpt.get().parse(is, doc);
            }

            makerCheckerService.submitDocument(doc, authentication.getName());
            return "redirect:/dashboard?uploadSuccess=true";

        } catch (Exception e) {
            model.addAttribute("uploadError", "Failed to parse document: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/checker/approve/{id}")
    public String approveDoc(@PathVariable Long id, @RequestParam(required = false) String remarks, Authentication authentication) {
        makerCheckerService.approveDocument(id, authentication.getName(), remarks);
        return "redirect:/dashboard?approved=true";
    }

    @PostMapping("/checker/reject/{id}")
    public String rejectDoc(@PathVariable Long id, @RequestParam(required = false) String remarks, Authentication authentication) {
        makerCheckerService.rejectDocument(id, authentication.getName(), remarks);
        return "redirect:/dashboard?rejected=true";
    }

    @PostMapping("/dashboard/config")
    public String updateConfig(@RequestParam String appName,
                               @RequestParam String version,
                               @RequestParam String release,
                               @RequestParam String watcherPath,
                               @RequestParam(required = false) String ldapEnabled,
                               @RequestParam String activeHandlers) {

        saveConfigValue("app_name", appName);
        saveConfigValue("version", version);
        saveConfigValue("release", release);
        saveConfigValue("watcher_folder_path", watcherPath);
        saveConfigValue("ldap_enabled", (ldapEnabled != null && ldapEnabled.equals("on")) ? "true" : "false");
        saveConfigValue("active_handlers", activeHandlers);

        return "redirect:/dashboard?configUpdated=true";
    }

    private void saveConfigValue(String key, String val) {
        configRepository.findByConfigKey(key).ifPresentOrElse(
            c -> { c.setConfigValue(val); configRepository.save(c); },
            () -> configRepository.save(new SystemConfig(key, val))
        );
    }

    @PostMapping("/admin/user/lock/{username}")
    public String lockUser(@PathVariable String username) {
        userService.lockUser(username);
        return "redirect:/dashboard?userStatus=true";
    }

    @PostMapping("/admin/user/unlock/{username}")
    public String unlockUser(@PathVariable String username) {
        userService.unlockUser(username);
        return "redirect:/dashboard?userStatus=true";
    }

    @PostMapping("/admin/user/reset/{username}")
    public String resetUserPassword(@PathVariable String username, @RequestParam String newPassword) {
        userService.resetPassword(username, newPassword);
        return "redirect:/dashboard?userStatus=true";
    }

    // Dynamic Download endpoints
    @GetMapping("/download/walkthrough")
    public ResponseEntity<byte[]> downloadWalkthrough() throws IOException {
        Map<String, String> configs = getSysConfigMap();
        String appName = configs.getOrDefault("app_name", "Software Development Document Environment");
        String version = configs.getOrDefault("version", "3.1.2");
        String release = configs.getOrDefault("release", "Release 2026.1");

        byte[] content = docGeneratorService.generateWalkthroughDocx(appName, version, release);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"walkthrough.docx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }

    @GetMapping("/download/specs")
    public ResponseEntity<byte[]> downloadSpecs() throws IOException {
        byte[] content = docGeneratorService.generateSpecsXlsx();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"specs_and_matrix.xlsx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }

    @GetMapping("/download/presentation")
    public ResponseEntity<byte[]> downloadPresentation() throws IOException {
        Map<String, String> configs = getSysConfigMap();
        String appName = configs.getOrDefault("app_name", "Software Development Document Environment");
        String version = configs.getOrDefault("version", "3.1.2");
        String release = configs.getOrDefault("release", "Release 2026.1");

        byte[] content = docGeneratorService.generatePresentationPptx(appName, version, release);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"architecture.pptx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);
    }
}
