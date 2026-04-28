package com.ajay.spring_security_demo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class TestController {

    @RequestMapping("/test")
    public String test() {
        return "test";
    }
}
