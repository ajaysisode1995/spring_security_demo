package com.ajay.spring_security_demo.dto;

import jakarta.annotation.Nonnull;
import lombok.*;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Nonnull
public class UserDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String mobile;
    private Set<String> roles;
}
