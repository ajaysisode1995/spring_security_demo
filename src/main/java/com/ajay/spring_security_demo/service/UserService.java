package com.ajay.spring_security_demo.service;

import com.ajay.spring_security_demo.dto.UserDTO;
import com.ajay.spring_security_demo.entity.User;
import com.ajay.spring_security_demo.req.UserCreatedRequest;
import com.ajay.spring_security_demo.req.UserUpdateRequest;
import com.ajay.spring_security_demo.res.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    UserResponse registerUser(UserCreatedRequest user);

    Page<UserDTO> getUsers(Pageable pageable);

     UserResponse updateUser(UserUpdateRequest user, Long id);

    UserResponse getUser(Long id);

     String deleteUser(Long id);

    String forgotPassword(String email);

    String resetPassword(String token, String newPassword, String confirmPassword);

}
