package com.ajay.spring_security_demo.controller;

import com.ajay.spring_security_demo.common.EmailUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/email")
public class EmailController {
    @Autowired
    private EmailUtils emailService;

    @PostMapping("/send")
    public String sendEmail(@RequestParam String to) {

        emailService.sendEmail(
                to,
                "Test Email",
                "Hello from Spring Boot 🚀"
        );

        return "Email sent successfully!";
    }
}
