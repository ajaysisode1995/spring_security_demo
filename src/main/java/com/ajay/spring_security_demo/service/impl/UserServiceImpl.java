package com.ajay.spring_security_demo.service.impl;

import com.ajay.spring_security_demo.dto.UserDTO;
import com.ajay.spring_security_demo.entity.PasswordResetToken;
import com.ajay.spring_security_demo.entity.Role;
import com.ajay.spring_security_demo.entity.User;
import com.ajay.spring_security_demo.exception.InvalidTokenException;
import com.ajay.spring_security_demo.exception.ResourceNotFoundException;
import com.ajay.spring_security_demo.repository.PasswordResetTokenRepository;
import com.ajay.spring_security_demo.repository.RoleRepository;
import com.ajay.spring_security_demo.repository.UserRepository;
import com.ajay.spring_security_demo.req.UserCreatedRequest;
import com.ajay.spring_security_demo.req.UserUpdateRequest;
import com.ajay.spring_security_demo.res.UserResponse;
import com.ajay.spring_security_demo.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Value("${app.password-reset.expiry-minutes:2}")
    private long expiryMinutes;

    @Value("${app.password-reset.reset-url-base:http://localhost:8282/api/v1/auth/reset-password}")
    private String resetUrlBase;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetTokenRepository tokenRepository;


    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, PasswordResetTokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRepository = tokenRepository;
    }

    @Override
    public UserResponse registerUser(UserCreatedRequest request) {

        // ✅ Check if user already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + request.getEmail());
        }
        Set<Role> roles = new HashSet<>();

        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            // This traditional loop does the exact same thing as the Stream
            for (String roleName : request.getRoles()) {
                Role role = roleRepository.findByName(roleName)
                        .orElseThrow(() -> new RuntimeException("Role not found with name: " + roleName));
                roles.add(role);
            }
        }
        if (roles.isEmpty()) {
            Role defaultRole = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("Default role USER not found"));
            roles.add(defaultRole);
        }
        // ✅ Encode password (DON’T modify DTO)
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // ✅ Build user
        User newUser = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(encodedPassword)
                .mobile(request.getMobile())
                .roles(roles)
                .build();

        // ✅ Save and return
        userRepository.save(newUser);
        Set<String> roleNames = newUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .firstName(newUser.getFirstName())
                .email(newUser.getEmail())
                .roles(roleNames)
                .build();
    }

    @Override
    public Page<UserDTO> getUsers(Pageable pageable) {
        log.info("Fetching users with pagination: {}", pageable);
        Page<User> userPage = userRepository.findAll(pageable);
        log.info("Fetched {} users", userPage.getTotalElements());
        return userPage.map(user -> {
            log.info("Mapping user: {}", user);
            Set<String> roleNames = user.getRoles()
                    .stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());
            log.info("Mapped roles: {}", roleNames);
            return UserDTO.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .mobile(user.getMobile())
                    .roles(roleNames)
                    .build();
        });
    }

    @Override
    public String forgotPassword(String email) {
        log.info("Forgot-password request for email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "Email", email));

        // invalidate any previous active tokens
        tokenRepository.invalidateAllForUser(user.getId());
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .userId(user.getId())
                .expiryDate(LocalDateTime.now().plusMinutes(expiryMinutes))
                .used(false)
                .build();
        tokenRepository.save(resetToken);

        String resetLink = resetUrlBase + "?token=" + token;
        log.info("Password reset link generated for {}: {}", user.getEmail(), resetLink);

        // TODO: send `resetLink` to user.getEmail() via email/SMS service.
        // For now we return it directly in the response (useful for testing).
        return resetLink;
    }

    @Override
    public String resetPassword(String token, String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.isBlank()) {
            throw new InvalidTokenException("New password must not be empty");
        }
        if (!newPassword.equals(confirmPassword.trim())) {
            throw new InvalidTokenException("New password and confirm password do not match");
        }

        PasswordResetToken tokens = tokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid reset token"));

        if (tokens.isUsed()) {
            throw new InvalidTokenException("Reset token has already been used");
        }
        if (tokens.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Reset token has expired");
        }

        User user = userRepository.findById(tokens.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "Id", tokens.getUserId().toString()));

        user.setPassword(confirmPassword);
        userRepository.save(user);

        tokens.setUsed(true);
        tokenRepository.save(tokens);

        log.info("Password reset successfully for user: {}", user.getEmail());
        return "Password has been reset successfully";
    }


    @Override
    public UserResponse updateUser(UserUpdateRequest request, Long id) {
        log.info("Updating user with id: {}", id);
        User existingUser = this.userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
log.info("Existing user: {}", existingUser);
        // Update fields from DTO
        existingUser.setFirstName(request.getFirstName());
        existingUser.setLastName(request.getLastName());
        existingUser.setMobile(request.getMobile());
    log.info("Updated user: {}", existingUser);
        // Save updated entity
        this.userRepository.save(existingUser);
log.info("User updated successfully");
        Set<String> roleNames = existingUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        // Map updated entity to Response DTO
        return UserResponse.builder()
                .firstName(existingUser.getFirstName())
                .email(existingUser.getEmail())
                .roles(roleNames) // Make sure you applied Option 1 (@JsonIgnore) or mapped to Set<String> here too
                .build();
    }


    @Override
    public UserResponse getUser(Long id) {
        log.info("Fetching user with id: {}", id);
        User userFromDB= this.userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", "Id", id.toString()));
        log.info("Fetched user: {}", userFromDB);
        Set<String> roleNames = userFromDB.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return UserResponse.builder()
                .firstName(userFromDB.getFirstName())
                .email(userFromDB.getEmail())
                .roles(roleNames)
                .build();
    }

    @Override
    public String deleteUser(Long id) {
        // ✅ Check if the user exists first
        log.info("Deleting user with id: {}", id);
        User existingUser = this.userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "Id", id.toString()));
        log.info("User found: {}", existingUser);
        // ✅ Delete the user
        this.userRepository.delete(existingUser);
        log.info("User deleted successfully");

        return "User deleted successfully with id: "+id;
    }
}
