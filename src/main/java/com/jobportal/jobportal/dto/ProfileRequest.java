package com.jobportal.jobportal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileRequest {
    private String phone;
    private String skills;
    private Integer experienceYears;
    private String education;
}