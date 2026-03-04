package com.jobsportal.jobs.JobsModel;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
public class Jobs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long jobsId;

    @NotBlank(message = "Job Title is Required")
    @Size(min = 3, max = 2000, message = "Job title must be between 3 and 100 characters")
    private String title;

    @NotBlank(message = "Job Description is required")
    @Size(min = 100, message = "Description must be atleast 20 characters")
    private String description;

    @NotBlank(message = "Skills are required")
    private String skills;

    @NotBlank(message = "Job location is required")
    private String location;
    @NotBlank(message = "Job experience must be mentioned atleast with 0-any")
    private String experience;

    @NotNull(message = "Job status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private Long company_id;

    @PastOrPresent(message = "Created date cannot be in the future")
    private Date createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date(System.currentTimeMillis());
    }
}
