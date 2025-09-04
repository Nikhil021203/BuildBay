package com.buildbay.buildbay.controller;

import com.buildbay.buildbay.model.User;
import com.buildbay.buildbay.repository.UserRepository;
import com.buildbay.buildbay.security.UserPrincipal;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserSelfController {

    private final UserRepository userRepository;

    /**
     * 4) User deletes own account.
     * Because User.projects has cascade + orphanRemoval, all their projects will be deleted too.
     */
    @DeleteMapping("/me")
    @Transactional
    public ResponseEntity<Void> deleteMyAccount(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User me = userRepository.findById(principal.getId()).orElse(null);
        if (me == null) {
            return ResponseEntity.notFound().build();
        }
        userRepository.delete(me); // cascades to projects
        return ResponseEntity.noContent().build();
    }
}
