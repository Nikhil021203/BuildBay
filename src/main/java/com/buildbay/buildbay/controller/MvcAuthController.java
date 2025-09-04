package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.dto.UserRegistrationDto;
import com.buildbay.buildbay.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class MvcAuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute("user") UserRegistrationDto userDto, Model model) {
        try {
            userService.registerUser(userDto);
            model.addAttribute("success", "Registration successful! Please login.");
            model.addAttribute("user", new UserRegistrationDto());
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
        }
        return "register";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }
}
