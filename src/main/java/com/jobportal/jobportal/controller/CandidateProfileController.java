package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.ProfileRequest;
import com.jobportal.jobportal.dto.ProfileResponse;
import com.jobportal.jobportal.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/candidate/profile")
@RequiredArgsConstructor
public class CandidateProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<ProfileResponse> get(Authentication auth) {
        return ResponseEntity.ok(profileService.getMyProfile(auth.getName()));
    }

    @PutMapping
    public ResponseEntity<ProfileResponse> save(@RequestBody ProfileRequest request,
                                                Authentication auth) {
        return ResponseEntity.ok(profileService.saveMyProfile(auth.getName(), request));
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> uploadResume(@RequestParam("file") MultipartFile file,
                                                        Authentication auth) {
        return ResponseEntity.ok(profileService.uploadResume(auth.getName(), file));
    }
}