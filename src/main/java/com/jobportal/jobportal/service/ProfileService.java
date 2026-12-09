package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.ProfileRequest;
import com.jobportal.jobportal.dto.ProfileResponse;
import com.jobportal.jobportal.entity.Application;
import com.jobportal.jobportal.entity.CandidateProfile;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.CandidateProfileRepository;
import com.jobportal.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CandidateProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    @Value("${app.upload.dir:uploads/resumes}")
    private String uploadDir;

    public ProfileResponse getMyProfile(String email) {
        User user = getUser(email);
        return toResponse(user, findOrNew(user));
    }

    public ProfileResponse saveMyProfile(String email, ProfileRequest request) {
        User user = getUser(email);
        CandidateProfile profile = findOrNew(user);

        profile.setPhone(request.getPhone());
        profile.setSkills(request.getSkills());
        profile.setExperienceYears(request.getExperienceYears());
        profile.setEducation(request.getEducation());

        return toResponse(user, profileRepository.save(profile));
    }

    public ProfileResponse uploadResume(String email, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a file");
        }
        String originalName = file.getOriginalFilename();
        if (!"application/pdf".equals(file.getContentType())
                || originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        User user = getUser(email);
        CandidateProfile profile = findOrNew(user);

        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            // Original naam use nahi karte (security): khud ka random naam banate hain
            String fileName = "resume_" + user.getId() + "_" + UUID.randomUUID() + ".pdf";
            Files.copy(file.getInputStream(), dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

            if (profile.getResumePath() != null) {
                Files.deleteIfExists(dir.resolve(profile.getResumePath()));
            }
            profile.setResumePath(fileName);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the file", e);
        }

        return toResponse(user, profileRepository.save(profile));
    }

    // Recruiter apne applicant ka resume dekhe
    public Resource getResumeForApplication(String recruiterEmail, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        String ownerEmail = application.getJob().getCompany().getRecruiter().getEmail();
        if (!ownerEmail.equals(recruiterEmail)) {
            throw new AccessDeniedException("This application does not belong to your job");
        }

        CandidateProfile profile = profileRepository.findByUserId(application.getCandidate().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate has not uploaded a resume"));

        if (profile.getResumePath() == null) {
            throw new ResourceNotFoundException("Candidate has not uploaded a resume");
        }

        Path file = Paths.get(uploadDir).toAbsolutePath().normalize()
                .resolve(profile.getResumePath()).normalize();
        if (!Files.exists(file)) {
            throw new ResourceNotFoundException("Resume file not found");
        }
        return new FileSystemResource(file);
    }

    // ---------- helpers ----------

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private CandidateProfile findOrNew(User user) {
        return profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            CandidateProfile p = new CandidateProfile();
            p.setUser(user);
            return p;
        });
    }

    private ProfileResponse toResponse(User user, CandidateProfile p) {
        return new ProfileResponse(user.getName(), user.getEmail(), p.getPhone(), p.getSkills(),
                p.getExperienceYears(), p.getEducation(), p.getResumePath() != null);
    }
}