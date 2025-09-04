package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.ProjectRepository;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.security.UserPrincipal;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class MvcUserController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public MvcUserController(UserRepository userRepository, ProjectRepository projectRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    @GetMapping("/dashboard")
    public String userDashboard(Authentication authentication, Model model) {
        // Get currently logged-in username
        String username = authentication.getName();

        // Find user by username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch projects owned by this user
        List<Project> userProjects = projectRepository.findByUser(user);

        // Add to model for Thymeleaf
        model.addAttribute("user", user);
        model.addAttribute("projects", userProjects);

        return "user-dashboard"; // Maps to user-dashboard.html
    }

        @GetMapping("/account")
    public String viewAccount(Model model, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User user = userRepository.findById(principal.getId()).orElseThrow();

        model.addAttribute("user", user);
        return "account"; // account.html
    }

    @PostMapping("/account/delete")
    public String deleteAccount(Authentication auth, HttpServletRequest request) throws ServletException {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        userRepository.deleteById(principal.getId());

        // Logout immediately after deletion
        request.logout();
        return "redirect:/?accountDeleted";

    }
}
