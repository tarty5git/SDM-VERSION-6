package com.cth.sdm;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.model.SystemConfig;
import com.cth.sdm.repository.AppUserRepository;
import com.cth.sdm.repository.SystemConfigRepository;
import com.cth.sdm.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private SystemConfigRepository configRepository;

    @BeforeEach
    public void setup() {
        userRepository.deleteAll();
        configRepository.deleteAll();
    }

    @Test
    public void testUserRegistrationAndOtp() {
        AppUser user = userService.registerUser("testmaker", "password123", "MAKER", "maker@test.com", "+1234567");

        assertNotNull(user);
        assertEquals("testmaker", user.getUsername());
        assertNotNull(user.getOtpSecret());
        assertFalse(user.isOtpVerified());

        // Verify correct OTP
        boolean verified = userService.verifyOtp("testmaker", user.getOtpSecret());
        assertTrue(verified);

        Optional<AppUser> verifiedUser = userRepository.findByUsername("testmaker");
        assertTrue(verifiedUser.isPresent());
        assertTrue(verifiedUser.get().isOtpVerified());
    }

    @Test
    public void testAccountLockoutAfterThreeFailedAttempts() {
        userService.registerUser("testlock", "password123", "MAKER", "lock@test.com", "+1234567");

        // Fail 3 times
        userService.recordFailedAttempt("testlock");
        userService.recordFailedAttempt("testlock");
        userService.recordFailedAttempt("testlock");

        Optional<AppUser> lockedUser = userRepository.findByUsername("testlock");
        assertTrue(lockedUser.isPresent());
        assertTrue(lockedUser.get().isLocked());

        // Attempting to authenticate should return false
        assertFalse(userService.authenticate("testlock", "password123"));

        // Admin unlock
        userService.unlockUser("testlock");
        Optional<AppUser> unlockedUser = userRepository.findByUsername("testlock");
        assertTrue(unlockedUser.isPresent());
        assertFalse(unlockedUser.get().isLocked());
        assertEquals(0, unlockedUser.get().getFailedAttempts());
    }

    @Test
    public void testPasswordExpiryVerification() {
        AppUser user = userService.registerUser("testexpire", "password123", "MAKER", "expire@test.com", "+1234567");

        // Manually set expiry date to past
        user.setPasswordExpiryDate(LocalDateTime.now().minusDays(1));
        userRepository.save(user);

        // Check password expiry trigger
        userService.checkPasswordExpiry("testexpire");

        Optional<AppUser> expiredUser = userRepository.findByUsername("testexpire");
        assertTrue(expiredUser.isPresent());
        assertTrue(expiredUser.get().isPasswordExpired());
    }

    @Test
    public void testLdapAuthenticationToggle() {
        userService.registerUser("testldap", "password123", "MAKER", "ldap@test.com", "+1234567");

        // Local auth is default (BCrypt password encoder matches raw vs encrypted)
        assertTrue(userService.authenticate("testldap", "password123"));
        assertFalse(userService.authenticate("testldap", "wrongpass"));

        // Enable LDAP simulation
        SystemConfig ldapCfg = new SystemConfig("ldap_enabled", "true");
        configRepository.save(ldapCfg);

        // LDAP active: should authenticate successfully using 'password' fallback or 'testldap123'
        assertTrue(userService.authenticate("testldap", "password"));
        assertTrue(userService.authenticate("testldap", "testldap123"));
        assertFalse(userService.authenticate("testldap", "wrongpass"));
    }
}
