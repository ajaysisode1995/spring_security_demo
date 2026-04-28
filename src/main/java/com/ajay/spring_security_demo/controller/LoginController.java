package com.ajay.spring_security_demo.controller;

import com.ajay.spring_security_demo.req.ForgotPasswordRequest;
import com.ajay.spring_security_demo.req.LoginRequest;
import com.ajay.spring_security_demo.req.ResetPasswordRequest;
import com.ajay.spring_security_demo.req.UserCreatedRequest;
import com.ajay.spring_security_demo.res.LoginResponse;
import com.ajay.spring_security_demo.res.UserResponse;
import com.ajay.spring_security_demo.security.JwtService;
import com.ajay.spring_security_demo.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class LoginController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserService userService;

    public LoginController(AuthenticationManager authManager, JwtService jwtService, UserService userService) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.userService = userService;
    }
    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody UserCreatedRequest userCreatedRequest){
        UserResponse userResponse=this.userService.registerUser(userCreatedRequest);
        return ResponseEntity.ok(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
      Authentication authentication =authManager.authenticate(
              new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
        String token=this.jwtService.generateToken(authentication.getName());
        LoginResponse loginResponse = LoginResponse.builder().token(token).build();
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgetPassword(@RequestBody ForgotPasswordRequest forgotPasswordRequest) {
            String resetLink=this.userService.forgotPassword(forgotPasswordRequest.getEmail());
        return ResponseEntity.ok("password reset link sent to your email"+resetLink);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest resetPasswordRequest) {
           String message= this.userService.resetPassword(resetPasswordRequest.getToken(),resetPasswordRequest.getNewPassword(),
                    resetPasswordRequest.getConfirmPassword());
        return ResponseEntity.ok(message);
    }
}
