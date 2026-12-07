package com.jobportal.jobportal.controller;

import com.jobportal.jobportal.dto.CompanyRequest;
import com.jobportal.jobportal.dto.CompanyResponse;
import com.jobportal.jobportal.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiter/company")
@RequiredArgsConstructor
public class RecruiterCompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyResponse> save(@Valid @RequestBody CompanyRequest request,
                                                Authentication authentication) {
        return ResponseEntity.ok(companyService.saveMyCompany(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<CompanyResponse> get(Authentication authentication) {
        return ResponseEntity.ok(companyService.getMyCompany(authentication.getName()));
    }
}