package com.buildbay.buildbay.security;

import com.buildbay.buildbay.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final User user;

    public UserPrincipal(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = user.getRole();
        if (role == null || role.isBlank()) {
            role = "ROLE_USER";
        }
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        // principal username shown by Spring Security (we authenticate by username or email in the loader)
        return user.getUsername();
    }

    //No, you don’t need @Override for getId() (or getUser()) because those methods are not part of the UserDetails interface that UserPrincipal implements.
    //@Override is only used when you are overriding a method from a superclass or interface.
    public Long getId() {
        return user.getId();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // adjust if you add expiry fields later
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // adjust if you add lockout later
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // adjust if you add credential expiry later
    }

    @Override
    public boolean isEnabled() {
        // Works whether your field is 'boolean active' or 'Boolean isActive' (with Lombok getter getIsActive()).
        try {
            // Prefer a standard boolean 'isActive()' if present
            return (boolean) User.class.getMethod("isActive").invoke(user);
        } catch (Exception ignored) {
            // Fallback for 'Boolean getIsActive()'
            try {
                Object val = User.class.getMethod("getIsActive").invoke(user);
                return Boolean.TRUE.equals(val);
            } catch (Exception e) {
                // If neither exists, default to true
                return true;
            }
        }
    }
}
