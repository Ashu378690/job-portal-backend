package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter/jobs")
@RequiredArgsConstructor
public class RecruiterJobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> create(@Valid @RequestBody JobRequest request,
                                              Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.create(auth.getName(), request));
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> myJobs(Authentication auth) {
        return ResponseEntity.ok(jobService.getMyJobs(auth.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> update(@PathVariable Long id,
                                              @Valid @RequestBody JobRequest request,
                                              Authentication auth) {
        return ResponseEntity.ok(jobService.update(auth.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        jobService.delete(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}