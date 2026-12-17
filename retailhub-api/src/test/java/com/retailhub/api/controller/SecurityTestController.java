package com.retailhub.api.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("test")
@RequestMapping("/api/v1/test-security")
public class SecurityTestController {

    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "Authenticated successfully";
    }
}