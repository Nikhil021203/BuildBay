package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.ProjectRepository;
import com.buildbay.buildbay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class MvcAdminController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    // Admin Dashboard with pagination & search
    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(defaultValue = "0") int userPage,
            @RequestParam(defaultValue = "0") int projectPage,
            @RequestParam(defaultValue = "") String userSearch,
            @RequestParam(defaultValue = "") String projectSearch,
            Model model
    ) {
        Pageable userPageable = PageRequest.of(userPage, 5);
        Pageable projectPageable = PageRequest.of(projectPage, 5);

        Page<User> users;
        if (!userSearch.isEmpty()) {
            users = userRepository.findByUsernameContainingIgnoreCase(userSearch, userPageable);
        } else {
            users = userRepository.findAll(userPageable);
        }

        Page<Project> projects;
        if (!projectSearch.isEmpty()) {
            projects = projectRepository.findByNameContainingIgnoreCase(projectSearch, projectPageable);
        } else {
            projects = projectRepository.findAll(projectPageable);
        }

        model.addAttribute("users", users);
        model.addAttribute("projects", projects);
        model.addAttribute("userSearch", userSearch);
        model.addAttribute("projectSearch", projectSearch);

        return "admin-dashboard";
    }

    // Delete User
    @PostMapping("/user/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/admin/dashboard?userDeleted";
    }

    // Delete Project
    @PostMapping("/project/delete/{id}")
    public String deleteProject(@PathVariable Long id) {
        projectRepository.deleteById(id);
        return "redirect:/admin/dashboard?projectDeleted";
    }
}
