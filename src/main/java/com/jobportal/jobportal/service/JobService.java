package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.entity.Company;
import com.jobportal.jobportal.entity.Job;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.exception.ResourceNotFoundException;
import com.jobportal.jobportal.repository.CompanyRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import com.jobportal.jobportal.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.jobportal.jobportal.dto.PageResponse;
import com.jobportal.jobportal.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    // ---------- Recruiter ----------

    public JobResponse create(String email, JobRequest request) {
        Company company = getCompanyOf(email);

        Job job = new Job();
        job.setCompany(company);
        job.setPostedAt(LocalDateTime.now());
        copyFields(job, request);

        return toResponse(jobRepository.save(job));
    }

    public List<JobResponse> getMyJobs(String email) {
        Company company = getCompanyOf(email);
        return jobRepository.findByCompanyId(company.getId())
                .stream().map(this::toResponse).toList();
    }

    public JobResponse update(String email, Long jobId, JobRequest request) {
        Job job = findOwnedJob(email, jobId);
        copyFields(job, request);
        return toResponse(jobRepository.save(job));
    }

    @Transactional
    public void delete(String email, Long jobId) {
        Job job = findOwnedJob(email, jobId);
        applicationRepository.deleteAll(applicationRepository.findByJobId(jobId));
        jobRepository.delete(job);
    }

    // ---------- Public ----------

    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream().map(this::toResponse).toList();
    }

    public PageResponse<JobResponse> searchJobs(String keyword, String location, JobType jobType,
                                                Double minSalary, int page, int size,
                                                String sortBy, String direction) {

        Set<String> allowed = Set.of("postedAt", "salaryMin", "salaryMax", "title");
        String sortField = allowed.contains(sortBy) ? sortBy : "postedAt";
        Sort.Direction dir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(dir, sortField));

        Page<Job> result = jobRepository.search(blankToNull(keyword), blankToNull(location),
                jobType, minSalary, pageable);

        List<JobResponse> content = result.getContent().stream().map(this::toResponse).toList();

        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
        return toResponse(job);
    }

    // ---------- Helpers ----------

    private Company getCompanyOf(String email) {
        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return companyRepository.findByRecruiterId(recruiter.getId())
                .orElseThrow(() -> new IllegalArgumentException("Create your company first"));
    }

    // Job exist karti hai aur isi recruiter ki hai, warna 404 / 403
    private Job findOwnedJob(String email, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));

        String ownerEmail = job.getCompany().getRecruiter().getEmail();
        if (!ownerEmail.equals(email)) {
            throw new AccessDeniedException("You can only modify your own jobs");
        }
        return job;
    }

    private void copyFields(Job job, JobRequest r) {
        job.setTitle(r.getTitle());
        job.setDescription(r.getDescription());
        job.setLocation(r.getLocation());
        job.setJobType(r.getJobType());
        job.setSalaryMin(r.getSalaryMin());
        job.setSalaryMax(r.getSalaryMax());
        job.setSkillsRequired(r.getSkillsRequired());
    }

    private JobResponse toResponse(Job j) {
        return new JobResponse(
                j.getId(), j.getTitle(), j.getDescription(), j.getLocation(),
                j.getJobType(), j.getSalaryMin(), j.getSalaryMax(), j.getSkillsRequired(),
                j.getPostedAt(), j.getCompany().getId(), j.getCompany().getName());
    }
}