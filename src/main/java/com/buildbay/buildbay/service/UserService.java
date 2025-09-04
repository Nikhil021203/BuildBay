package com.buildbay.buildbay.service;

import com.buildbay.buildbay.dto.UserRegistrationDto;
import com.buildbay.buildbay.dto.UserResponseDto;
import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDto registerUser(UserRegistrationDto dto) {
        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role("ROLE_USER") 
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        return new UserResponseDto(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail() , savedUser.getRole());
    }
}
