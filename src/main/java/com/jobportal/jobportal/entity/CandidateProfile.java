package com.jobportal.jobportal.entity;

import jakarta.persistence.*;
import lombok.*;

    @Entity
    @Table(name = "candidate_profiles")
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public class CandidateProfile {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @OneToOne
        @JoinColumn(name = "user_id", nullable = false, unique = true)
        private User user;

        private String phone;

        @Column(length = 500)
        private String skills;

        private Integer experienceYears;

        private String education;

        private String resumePath;
    }
