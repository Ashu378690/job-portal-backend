package com.jobportal.jobportal.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/api/me")
    public Map<String, String> me(Authentication authentication) {
        return Map.of(
                "email", authentication.getName(),
                "authorities", authentication.getAuthorities().toString());
    }

    @GetMapping("/api/candidate/ping")
    public Map<String, String> candidatePing() {
        return Map.of("message", "Hello candidate");
    }

    @GetMapping("/api/recruiter/ping")
    public Map<String, String> recruiterPing() {
        return Map.of("message", "Hello recruiter");
    }

    @GetMapping("/api/admin/ping")
    public Map<String, String> adminPing() {
        return Map.of("message", "Hello admin");
    }
}