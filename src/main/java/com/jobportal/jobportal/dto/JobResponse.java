package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.entity.JobType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String location;
    private JobType jobType;
    private Integer salaryMin;
    private Integer salaryMax;
    private String skillsRequired;
    private LocalDateTime postedAt;
    private Long companyId;
    private String companyName;
}