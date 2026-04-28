package com.ajay.spring_security_demo.config;

import com.ajay.spring_security_demo.entity.Role;
import com.ajay.spring_security_demo.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    // ✅ Convert roles → authorities
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return Set.of(new SimpleGrantedAuthority("ROLE_GUEST"));
        }

        return user.getRoles()
                .stream()
                .map(Role::getAuthority) // e.g. ROLE_ADMIN
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // login using email
    }

    // ✅ Account flags (you can customize later)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    // ✅ Optional: expose full User
    public User getUser() {
        return user;
    }
}