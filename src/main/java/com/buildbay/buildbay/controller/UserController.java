package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.dto.UserResponseDto;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    // Returns the logged-in user's profile
@GetMapping("/me")
public UserResponseDto me(Authentication auth) {
    UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
    User user = userRepository.findById(principal.getId()).orElseThrow();
    return new UserResponseDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
}

}
