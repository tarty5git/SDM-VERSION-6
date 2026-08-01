package com.cth.sdm.config;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserService userService;

    @Autowired
    public CustomAuthenticationProvider(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        String password = authentication.getCredentials().toString();

        Optional<AppUser> userOpt = userService.findByUsername(username);
        if (userOpt.isEmpty()) {
            throw new BadCredentialsException("Invalid username or password.");
        }

        AppUser user = userOpt.get();

        if (user.isLocked()) {
            throw new LockedException("Your account is locked due to multiple failed login attempts. Contact an Administrator to unlock.");
        }

        boolean success = userService.authenticate(username, password);

        if (success) {
            userService.resetFailedAttempts(username);

            List<GrantedAuthority> authorities = new ArrayList<>();
            // Map our roles to ROLE_ prefixed authorities
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().toUpperCase()));

            return new UsernamePasswordAuthenticationToken(username, password, authorities);
        } else {
            userService.recordFailedAttempt(username);
            throw new BadCredentialsException("Invalid username or password.");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
