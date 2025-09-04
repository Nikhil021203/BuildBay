package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.service.UserService;
import com.buildbay.buildbay.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    // Health check
    @GetMapping("/ping")
    public String ping() {
        return "Server is running ✅";
    }

    // Create a new user (for quick tests only)
    // @PostMapping("/register")
    // public User registerUser(@RequestBody User user) {
    //     return userService.registerUser(user);
    // }

    // Get all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Find user by ID
    @GetMapping("/users/{id}")
    public Optional<User> getUserById(@PathVariable Long id) {
        return userRepository.findById(id);
    }

    // Create a new project
    @PostMapping("/projects")
    public Project createProject(@RequestBody Project project) {
        return projectRepository.save(project);
    }

    // Get all projects
    @GetMapping("/projects")
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }
}
