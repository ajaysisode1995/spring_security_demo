package com.ajay.spring_security_demo.controller;

import com.ajay.spring_security_demo.dto.UserDTO;
import com.ajay.spring_security_demo.req.UserUpdateRequest;
import com.ajay.spring_security_demo.res.UserResponse;
import com.ajay.spring_security_demo.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PutMapping
    public ResponseEntity<?> updateUser(@RequestBody UserUpdateRequest updateRequest, @PathVariable Long id){
        UserResponse userResponse=this.userService.updateUser(updateRequest,id);

        return ResponseEntity.ok(userResponse);
    }
    @GetMapping
    public ResponseEntity<?> getUsers(Pageable pageable){
        Page<UserDTO> userDTOS=this.userService.getUsers(pageable);
        Page<UserResponse> users=userDTOS
                .map(user->UserResponse
                        .builder()
                        .firstName(user.getFirstName())
                        .email(user.getEmail())
                        .roles(user.getRoles())
                        .build());
        return ResponseEntity.ok(users);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id){
        return ResponseEntity.ok(this.userService.getUser(id));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id){
        return ResponseEntity.ok(this.userService.deleteUser(id));
    }
}
