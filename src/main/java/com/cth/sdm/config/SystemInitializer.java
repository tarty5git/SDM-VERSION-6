package com.cth.sdm.config;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.SystemConfig;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SystemInitializer implements CommandLineRunner {

    private final SystemConfigRepository configRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public SystemInitializer(SystemConfigRepository configRepository,
                             AppUserRepository userRepository,
                             PasswordEncoder passwordEncoder) {
        this.configRepository = configRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed configs if empty
        seedConfig("app_name", "Software Development Document Environment");
        seedConfig("version", "3.1.2");
        seedConfig("release", "Release 2026.1");
        seedConfig("default_doc_title", "SDLC Phase Artifact");
        seedConfig("default_doc_desc", "Automatically parsed phase document deliverable.");
        seedConfig("default_doc_version", "V1.0.0");
        seedConfig("default_doc_code", "SDLC-DEL-DEFAULT");
        seedConfig("watcher_folder_path", "uploads");
        seedConfig("ldap_enabled", "false");
        seedConfig("active_handlers", "docx,xlsx,pptx,xml,txt");

        // Seed Users if empty
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser u = new AppUser();
            u.setUsername("admin");
            u.setPassword(passwordEncoder.encode("password"));
            u.setRole("ADMIN");
            u.setEmail("admin@cth.com");
            u.setPhone("+123456789");
            u.setLocked(false);
            u.setOtpVerified(true);
            u.setPasswordExpired(false);
            u.setPasswordExpiryDate(LocalDateTime.now().plusDays(30));
            userRepository.save(u);
        }

        if (userRepository.findByUsername("maker").isEmpty()) {
            AppUser u = new AppUser();
            u.setUsername("maker");
            u.setPassword(passwordEncoder.encode("password"));
            u.setRole("MAKER");
            u.setEmail("maker@cth.com");
            u.setPhone("+123456780");
            u.setLocked(false);
            u.setOtpVerified(true);
            u.setPasswordExpired(false);
            u.setPasswordExpiryDate(LocalDateTime.now().plusDays(30));
            userRepository.save(u);
        }

        if (userRepository.findByUsername("checker").isEmpty()) {
            AppUser u = new AppUser();
            u.setUsername("checker");
            u.setPassword(passwordEncoder.encode("password"));
            u.setRole("CHECKER");
            u.setEmail("checker@cth.com");
            u.setPhone("+123456781");
            u.setLocked(false);
            u.setOtpVerified(true);
            u.setPasswordExpired(false);
            u.setPasswordExpiryDate(LocalDateTime.now().plusDays(30));
            userRepository.save(u);
        }

        System.out.println("[INITIALIZER] SystemConfig and default Users seeded successfully.");
    }

    private void seedConfig(String key, String val) {
        if (configRepository.findByConfigKey(key).isEmpty()) {
            configRepository.save(new SystemConfig(key, val));
        }
    }
}
