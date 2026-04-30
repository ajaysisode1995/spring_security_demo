package com.ajay.spring_security_demo.controller;

import com.ajay.spring_security_demo.common.PaginationHelper;
import com.ajay.spring_security_demo.dto.UserDTO;
import com.ajay.spring_security_demo.req.UserUpdateRequest;
import com.ajay.spring_security_demo.res.PageableResponse;
import com.ajay.spring_security_demo.res.UserResponse;
import com.ajay.spring_security_demo.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/user")
@Slf4j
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
        log.info("Fetching users with pagination: {}", pageable);
        Page<UserDTO> userDTOS=this.userService.getUsers(pageable);
        log.info("Fetched {} users", userDTOS.getTotalElements());
        PageableResponse<UserResponse> response = PaginationHelper.getPageableResponse(userDTOS, UserResponse.class);
        log.info("Mapped response: {}", response);
        return ResponseEntity.ok(response);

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
