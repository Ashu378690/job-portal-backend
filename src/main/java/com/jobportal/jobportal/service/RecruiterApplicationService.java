package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.ApplicantResponse;
import com.jobportal.jobportal.entity.Application;
import com.jobportal.jobportal.entity.ApplicationStatus;
import com.jobportal.jobportal.entity.Job;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecruiterApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;

    // Apni job ke saare applicants
    public List<ApplicantResponse> getApplicants(String email, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        checkOwner(job, email);

        return applicationRepository.findByJobId(jobId)
                .stream().map(this::toResponse).toList();
    }

    // Application ka status badlo
    public ApplicantResponse updateStatus(String email, Long applicationId, ApplicationStatus status) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        checkOwner(application.getJob(), email);

        application.setStatus(status);
        return toResponse(applicationRepository.save(application));
    }

    private void checkOwner(Job job, String email) {
        String ownerEmail = job.getCompany().getRecruiter().getEmail();
        if (!ownerEmail.equals(email)) {
            throw new AccessDeniedException("This job does not belong to you");
        }
    }

    private ApplicantResponse toResponse(Application a) {
        return new ApplicantResponse(
                a.getId(), a.getCandidate().getId(), a.getCandidate().getName(),
                a.getCandidate().getEmail(), a.getStatus(), a.getCoverNote(), a.getAppliedAt());
    }
}
