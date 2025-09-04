package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.dto.ProjectCreateRequestDto;
import com.buildbay.buildbay.dto.ProjectResponseDto;
import com.buildbay.buildbay.dto.ProjectUpdateRequestDto;
import com.buildbay.buildbay.model.Project;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.ProjectRepository;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    // ✅ Helper: convert Project → ResponseDto
    private ProjectResponseDto toDto(Project p) {
        return new ProjectResponseDto(
                p.getId(),
                p.getName(),
                p.getShortDescription(),
                p.getDescription(),
                p.getThumbnailUrl(),
                p.getPrice(),
                p.getCurrency(),
                p.getUser() != null ? p.getUser().getUsername() : null
        );
    }

    // 1) PUBLIC: list all projects
    @GetMapping
    public List<ProjectResponseDto> listAll() {
        return projectRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // 1b) PUBLIC: get project by id
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> getOne(@PathVariable Long id) {
        Optional<Project> p = projectRepository.findById(id);
        return p.map(project -> ResponseEntity.ok(toDto(project)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 2) AUTH REQUIRED: create project
    @PostMapping
    public ResponseEntity<ProjectResponseDto> create(
            @Valid @RequestBody ProjectCreateRequestDto dto,
            Authentication auth
    ) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User owner = userRepository.findById(principal.getId()).orElseThrow();

        Project toSave = Project.builder()
                .user(owner)
                .name(dto.getName())
                .shortDescription(dto.getShortDescription())
                .description(dto.getDescription())
                .thumbnailUrl(dto.getThumbnailUrl())
                .price(dto.getPrice() != null ? dto.getPrice() : 0.0)
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "INR")
                .visibility(Project.Visibility.PUBLISHED) // default
                .build();

        Project saved = projectRepository.save(toSave);
        return ResponseEntity
                .created(URI.create("/api/projects/" + saved.getId()))
                .body(toDto(saved));
    }

    // 3) AUTH REQUIRED: update project (owner only)
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateRequestDto dto,
            Authentication auth
    ) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!project.getUser().getId().equals(principal.getId())) {
            throw new AccessDeniedException("You can only update your own projects.");
        }

        // Apply updates if provided
        if (dto.getName() != null) project.setName(dto.getName());
        if (dto.getShortDescription() != null) project.setShortDescription(dto.getShortDescription());
        if (dto.getDescription() != null) project.setDescription(dto.getDescription());
        if (dto.getThumbnailUrl() != null) project.setThumbnailUrl(dto.getThumbnailUrl());
        if (dto.getPrice() != null) project.setPrice(dto.getPrice());
        if (dto.getCurrency() != null) project.setCurrency(dto.getCurrency());

        Project updated = projectRepository.save(project);
        return ResponseEntity.ok(toDto(updated));
    }

    // 4) Delete project: owner OR admin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            if (!projectRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }
            projectRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }

        boolean mine = projectRepository.existsByIdAndUser_Id(id, principal.getId());
        if (!mine) {
            throw new AccessDeniedException("You can only delete your own projects.");
        }
        projectRepository.deleteByIdAndUser_Id(id, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
