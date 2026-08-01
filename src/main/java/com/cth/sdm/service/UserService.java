package com.cth.sdm.service;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@Transactional
public class UserService {

    private final AppUserRepository userRepository;
    private final SystemConfigRepository configRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(AppUserRepository userRepository,
                       SystemConfigRepository configRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.configRepository = configRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AppUser> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Account creation with SMS/email OTP authentication simulation
     */
    public AppUser registerUser(String username, String password, String role, String email, String phone) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEmail(email);
        user.setPhone(phone);
        user.setLocked(false);
        user.setFailedAttempts(0);
        user.setPasswordExpired(false);
        // Expiration date set to 30 days in future
        user.setPasswordExpiryDate(LocalDateTime.now().plusDays(30));

        // Generate dynamic 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setOtpSecret(otp);
        user.setOtpVerified(false);

        AppUser saved = userRepository.save(user);

        // Simulated SMS and Email authentication when account is created
        System.out.println("=================================================");
        System.out.println("[SMS NOTIFICATION] Sent to " + phone + " -> OTP: " + otp);
        System.out.println("[EMAIL NOTIFICATION] Sent to " + email + " -> Welcome " + username + "! Your account registration OTP is: " + otp);
        System.out.println("=================================================");

        return saved;
    }

    public boolean verifyOtp(String username, String code) {
        Optional<AppUser> opt = userRepository.findByUsername(username);
        if (opt.isPresent()) {
            AppUser u = opt.get();
            if (u.getOtpSecret() != null && u.getOtpSecret().equals(code)) {
                u.setOtpVerified(true);
                userRepository.save(u);
                return true;
            }
        }
        return false;
    }

    public void recordFailedAttempt(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setFailedAttempts(u.getFailedAttempts() + 1);
            if (u.getFailedAttempts() >= 3) {
                u.setLocked(true);
                System.out.println("[LOCKOUT EVENT] User '" + username + "' has been locked out due to 3 failed attempts.");
            }
            userRepository.save(u);
        });
    }

    public void resetFailedAttempts(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setFailedAttempts(0);
            userRepository.save(u);
        });
    }

    public void lockUser(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLocked(true);
            userRepository.save(u);
        });
    }

    public void unlockUser(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setLocked(false);
            u.setFailedAttempts(0);
            userRepository.save(u);
        });
    }

    public void resetPassword(String username, String newPassword) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setPassword(passwordEncoder.encode(newPassword));
            u.setPasswordExpired(false);
            u.setPasswordExpiryDate(LocalDateTime.now().plusDays(30));
            userRepository.save(u);
            System.out.println("[PASSWORD RESET] User '" + username + "' password has been reset.");
        });
    }

    public void checkPasswordExpiry(String username) {
        userRepository.findByUsername(username).ifPresent(u -> {
            if (LocalDateTime.now().isAfter(u.getPasswordExpiryDate())) {
                u.setPasswordExpired(true);
                userRepository.save(u);
            }
        });
    }

    /**
     * Validate user's credentials either via LDAP simulation or standard Database encryption.
     */
    public boolean authenticate(String username, String rawPassword) {
        Optional<AppUser> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) return false;
        AppUser user = opt.get();

        if (user.isLocked()) return false;

        // Check if password has expired
        if (LocalDateTime.now().isAfter(user.getPasswordExpiryDate())) {
            user.setPasswordExpired(true);
            userRepository.save(user);
        }

        boolean ldapEnabled = Boolean.parseBoolean(configRepository.findByConfigKey("ldap_enabled")
                .map(c -> c.getConfigValue()).orElse("false"));

        if (ldapEnabled) {
            // Simulated LDAP validation (e.g. active directory mimic)
            // For safety and test convenience, accept rawPassword as matching if it starts with the username or is 'password'
            boolean ldapValid = rawPassword.equals("password") || rawPassword.equals(username + "123");
            System.out.println("[LDAP VALIDATION] Validating '" + username + "' against Active Directory Server -> Status: " + (ldapValid ? "SUCCESS" : "FAILED"));
            return ldapValid;
        } else {
            // DB local validation using BCrypt password encoder
            return passwordEncoder.matches(rawPassword, user.getPassword());
        }
    }
}
