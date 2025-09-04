package com.buildbay.buildbay.repository;

import com.buildbay.buildbay.model.User;

import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    // UserRepository.java
    Page<User> findByUsernameContainingIgnoreCase(String username, org.springframework.data.domain.Pageable userPageable);

}
