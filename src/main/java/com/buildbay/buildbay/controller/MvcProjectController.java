package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.ProjectRepository;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/projects")
@RequiredArgsConstructor
public class MvcProjectController {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    // ✅ 1. List all projects (public)
    @GetMapping
    public String listProjects(Model model) {
        List<Project> projects = projectRepository.findAll();
        model.addAttribute("projects", projects);
        return "projects"; // → templates/projects.html
    }

    // ✅ 2. View single project
    @GetMapping("/{id}")
    public String projectDetail(@PathVariable Long id, Model model) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));
        model.addAttribute("project", project);
        return "project-detail"; // → templates/project-detail.html
    }

    // ✅ 3. Show create project form
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("project", new Project());
        return "project-create"; // → templates/project-create.html
    }

    // ✅ 4. Handle create project (POST)
    @PostMapping("/create")
    public String createProject(
            @Valid @ModelAttribute("project") Project project,
            BindingResult result,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "project-create";
        }

        if (auth == null || !auth.isAuthenticated()) {
            redirectAttributes.addFlashAttribute("error", "You must be logged in to create a project.");
            return "redirect:/login";
        }

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User owner = userRepository.findById(principal.getId()).orElseThrow();

        project.setUser(owner);
        projectRepository.save(project);

        redirectAttributes.addFlashAttribute("success", "Project created successfully!");
        return "redirect:/projects";
    }

    // ✅ 5. Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, Authentication auth) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        if (!project.getUser().getId().equals(principal.getId())) {
            throw new SecurityException("You can only edit your own projects");
        }

        model.addAttribute("project", project);
        return "project-edit"; // → templates/project-edit.html
    }

    // ✅ 6. Handle edit project
    @PostMapping("/edit/{id}")
    public String updateProject(
            @PathVariable Long id,
            @Valid @ModelAttribute("project") Project formProject,
            BindingResult result,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "project-edit";
        }

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        if (!project.getUser().getId().equals(principal.getId())) {
            throw new SecurityException("You can only update your own projects");
        }

        // update fields
        project.setName(formProject.getName());
        project.setShortDescription(formProject.getShortDescription());
        project.setDescription(formProject.getDescription());
        project.setThumbnailUrl(formProject.getThumbnailUrl());
        project.setPrice(formProject.getPrice());
        project.setCurrency(formProject.getCurrency());

        projectRepository.save(project);

        redirectAttributes.addFlashAttribute("success", "Project updated successfully!");
        return "redirect:/dashboard";
    }

    // ✅ 7. Delete project
    @GetMapping("/delete/{id}")
    public String deleteProject(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !project.getUser().getId().equals(principal.getId())) {
            throw new SecurityException("You can only delete your own projects");
        }

        projectRepository.delete(project);
        redirectAttributes.addFlashAttribute("success", "Project deleted successfully!");
        return "redirect:/projects";
    }
}
