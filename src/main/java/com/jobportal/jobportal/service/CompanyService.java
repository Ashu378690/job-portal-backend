package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.CompanyRequest;
import com.jobportal.jobportal.dto.CompanyResponse;
import com.jobportal.jobportal.entity.Company;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.repository.CompanyRepository;
import com.jobportal.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    // Recruiter ki company banao ya update karo (ek recruiter = ek company)
    public CompanyResponse saveMyCompany(String email, CompanyRequest request) {
        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Company company = companyRepository.findByRecruiterId(recruiter.getId())
                .orElseGet(Company::new);

        company.setRecruiter(recruiter);
        company.setName(request.getName());
        company.setLocation(request.getLocation());
        company.setWebsite(request.getWebsite());
        company.setDescription(request.getDescription());

        return toResponse(companyRepository.save(company));
    }

    public CompanyResponse getMyCompany(String email) {
        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Company company = companyRepository.findByRecruiterId(recruiter.getId())
                .orElseThrow(() -> new IllegalArgumentException("Company not found. Create one first"));

        return toResponse(company);
    }

    private CompanyResponse toResponse(Company c) {
        return new CompanyResponse(c.getId(), c.getName(), c.getLocation(), c.getWebsite(), c.getDescription());
    }
}