package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiter/applications")
@RequiredArgsConstructor
public class RecruiterResumeController {

    private final ProfileService profileService;

    @GetMapping("/{applicationId}/resume")
    public ResponseEntity<Resource> resume(@PathVariable Long applicationId, Authentication auth) {
        Resource file = profileService.getResumeForApplication(auth.getName(), applicationId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\"")
                .body(file);
    }
}