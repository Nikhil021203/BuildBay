package com.buildbay.buildbay.config;

import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdminUser() {
        return args -> {
            // Create a default admin if it doesn't exist
            String adminUsername = "admin";
            if (userRepository.findByUsername(adminUsername).isEmpty()) {
                User admin = User.builder()
                        .username(adminUsername)
                        .email("admin@buildbay.local")
                        .password(passwordEncoder.encode("admin123")) // change in prod
                        .role("ROLE_ADMIN")
                        .active(true)
                        .build();
                userRepository.save(admin);
                System.out.println("✔ Seeded admin user -> username: admin, password: admin123");
            }
        };
    }
}
