package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.ApplicationResponse;
import com.jobportal.jobportal.entity.*;
import com.jobportal.jobportal.exception.DuplicateResourceException;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User candidate() {
        User u = new User();
        u.setId(1L);
        u.setEmail("ashfaq@gmail.com");
        u.setRole(Role.CANDIDATE);
        return u;
    }

    private Job job() {
        Company c = new Company();
        c.setName("TCS");
        Job j = new Job();
        j.setCompany(c);
        j.setTitle("Java Backend Developer");
        return j;
    }

    @Test
    void apply_success_createsApplicationWithAppliedStatus() {
        when(userRepository.findByEmail("ashfaq@gmail.com")).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(job()));
        when(applicationRepository.existsByJobIdAndCandidateId(2L, 1L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse response = applicationService.apply("ashfaq@gmail.com", 2L, "Interested");

        assertEquals(ApplicationStatus.APPLIED, response.getStatus());
        assertEquals("TCS", response.getCompanyName());
        assertEquals("Interested", response.getCoverNote());
    }

    @Test
    void apply_twiceToSameJob_throwsDuplicate() {
        when(userRepository.findByEmail("ashfaq@gmail.com")).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(2L)).thenReturn(Optional.of(job()));
        when(applicationRepository.existsByJobIdAndCandidateId(2L, 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> applicationService.apply("ashfaq@gmail.com", 2L, null));

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void apply_toMissingJob_throwsNotFound() {
        when(userRepository.findByEmail("ashfaq@gmail.com")).thenReturn(Optional.of(candidate()));
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> applicationService.apply("ashfaq@gmail.com", 999L, null));
    }
}

