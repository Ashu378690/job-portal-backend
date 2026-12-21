package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.UserResponse;
import com.jobportal.jobportal.entity.Role;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import com.jobportal.jobportal.repository.ApplicationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;   // baaki fields ke saath

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole()))
                .toList();
    }

    public void deleteUser(Long userId, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getEmail().equals(adminEmail)) {
            throw new IllegalArgumentException("You cannot delete your own account");
        }
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("You cannot delete another admin");
        }
        userRepository.delete(user);
    }

    @Transactional
    public void deleteJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found with id: " + jobId);
        }
        applicationRepository.deleteAll(applicationRepository.findByJobId(jobId));
        jobRepository.deleteById(jobId);
    }
}