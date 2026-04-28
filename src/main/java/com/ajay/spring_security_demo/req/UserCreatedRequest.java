package com.ajay.spring_security_demo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreatedRequest {
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String mobile;
        private Set<String> roles; // role names
}
