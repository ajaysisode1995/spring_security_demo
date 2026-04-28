package com.ajay.spring_security_demo.controller;

import com.ajay.spring_security_demo.entity.Role;
import com.ajay.spring_security_demo.repository.RoleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/role")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    @PostMapping
    public ResponseEntity<?> setRoles(@RequestBody Role role){
        return ResponseEntity.ok(this.roleRepository.save(role));
    }
}
