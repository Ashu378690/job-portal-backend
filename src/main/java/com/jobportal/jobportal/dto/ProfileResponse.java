package com.jobportal.jobportal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ProfileResponse {
    private String name;
    private String email;
    private String phone;
    private String skills;
    private Integer experienceYears;
    private String education;
    private boolean resumeUploaded;
}