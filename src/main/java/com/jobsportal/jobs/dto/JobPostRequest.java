package com.jobsportal.jobs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobPostRequest(
                @NotBlank(message = "Job Title is Required") @Size(min = 3, max = 2000, message = "Job title must be between 3 and 100 characters") String title,

                @NotBlank(message = "Job Description is required") @Size(min = 100, message = "Description must be atleast 20 characters") String description,

                @NotBlank(message = "Skills are required") String skills,

                @NotBlank(message = "Job location is required") String location,

                @NotBlank(message = "Job experience must be mentioned atleast with 0-any") String experience,

                @NotBlank(message = "Job status is required") String status,

                @NotBlank(message = "please mention company Id") Long company_id) {
}
