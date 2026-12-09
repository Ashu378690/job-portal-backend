package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.ApplicantResponse;
import com.jobportal.jobportal.dto.StatusUpdateRequest;
import com.jobportal.jobportal.service.RecruiterApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
@RequiredArgsConstructor
public class RecruiterApplicationController {

    private final RecruiterApplicationService service;

    @GetMapping("/jobs/{jobId}/applicants")
    public ResponseEntity<List<ApplicantResponse>> applicants(@PathVariable Long jobId,
                                                              Authentication auth) {
        return ResponseEntity.ok(service.getApplicants(auth.getName(), jobId));
    }

    @PatchMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApplicantResponse> updateStatus(@PathVariable Long applicationId,
                                                          @Valid @RequestBody StatusUpdateRequest request,
                                                          Authentication auth) {
        return ResponseEntity.ok(service.updateStatus(auth.getName(), applicationId, request.getStatus()));
    }
}