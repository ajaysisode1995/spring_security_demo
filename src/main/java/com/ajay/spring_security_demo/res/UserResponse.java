package com.ajay.spring_security_demo.res;

import com.ajay.spring_security_demo.entity.Role;
import lombok.*;

import java.util.Set;

@NoArgsConstructor
@Data
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String firstName;
    private String email;
    private Set<String> roles;
}
