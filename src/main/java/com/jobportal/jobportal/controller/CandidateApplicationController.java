package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.dto.ApplyRequest;
import com.jobportal.jobportal.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId,
                                                     @RequestBody(required = false) ApplyRequest request,
                                                     Authentication auth) {
        String note = (request == null) ? null : request.getCoverNote();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(auth.getName(), jobId, note));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponse>> myApplications(Authentication auth) {
        return ResponseEntity.ok(applicationService.getMyApplications(auth.getName()));
    }
}
