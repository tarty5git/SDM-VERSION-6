package com.cth.sdm.controller;

import com.cth.sdm.model.AppUser;
import com.cth.sdm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid credentials or locked out. Please check your username/password.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have successfully logged out.");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new AppUser());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String role,
                             @RequestParam String email,
                             @RequestParam String phone,
                             Model model) {
        if (userService.findByUsername(username).isPresent()) {
            model.addAttribute("errorMessage", "Username already exists.");
            return "register";
        }

        AppUser user = userService.registerUser(username, password, role, email, phone);
        model.addAttribute("username", username);
        model.addAttribute("phone", phone);
        model.addAttribute("email", email);
        model.addAttribute("infoMessage", "OTP sent to " + phone + " and " + email + ". Enter it below to complete registration.");

        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String doVerifyOtp(@RequestParam String username,
                              @RequestParam String otp,
                              Model model) {
        boolean verified = userService.verifyOtp(username, otp);
        if (verified) {
            model.addAttribute("successMessage", "Account verified successfully! Please log in.");
            return "login";
        } else {
            model.addAttribute("errorMessage", "Invalid OTP code. Please try again.");
            model.addAttribute("username", username);
            return "verify-otp";
        }
    }

    @PostMapping("/reset-password")
    public String doResetPassword(@RequestParam String username,
                                  @RequestParam String newPassword,
                                  Model model) {
        Optional<AppUser> user = userService.findByUsername(username);
        if (user.isPresent()) {
            userService.resetPassword(username, newPassword);
            model.addAttribute("successMessage", "Password has been successfully reset! Please log in.");
        } else {
            model.addAttribute("errorMessage", "Username not found.");
        }
        return "login";
    }
}
