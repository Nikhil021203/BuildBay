package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.dto.UserResponseDto;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    // List all users (ADMIN only)
    // @GetMapping("/users")
    // public List<User> listUsers() {
    // return userRepository.findAll();
    // }

    // or for dto
    @GetMapping("/users")
    public List<UserResponseDto> listUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponseDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole()))
                .toList();
    }

    // Delete a user by ID (ADMIN only)
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
