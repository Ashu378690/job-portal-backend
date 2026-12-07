package com.jobportal.jobportal.dto;

import com.jobportal.jobportal.entity.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    private String location;

    @NotNull(message = "Job type is required")
    private JobType jobType;

    private Integer salaryMin;
    private Integer salaryMax;
    private String skillsRequired;
}