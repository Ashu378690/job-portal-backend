package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.entity.Application;
import com.jobportal.jobportal.entity.ApplicationStatus;
import com.jobportal.jobportal.entity.Job;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.exception.DuplicateResourceException;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public ApplicationResponse apply(String email, Long jobId, String coverNote) {
        User candidate = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        if (applicationRepository.existsByJobIdAndCandidateId(jobId, candidate.getId())) {
            throw new DuplicateResourceException("You have already applied to this job");
        }

        Application application = new Application();
        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setCoverNote(coverNote);
        application.setAppliedAt(LocalDateTime.now());

        return toResponse(applicationRepository.save(application));
    }

    public List<ApplicationResponse> getMyApplications(String email) {
        User candidate = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return applicationRepository.findByCandidateId(candidate.getId())
                .stream().map(this::toResponse).toList();
    }

    private ApplicationResponse toResponse(Application a) {
        return new ApplicationResponse(
                a.getId(), a.getJob().getId(), a.getJob().getTitle(),
                a.getJob().getCompany().getName(), a.getStatus(),
                a.getCoverNote(), a.getAppliedAt());
    }
}