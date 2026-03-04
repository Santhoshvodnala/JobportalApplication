package com.jobsportal.jobs.dto;

public record JobResponse(
                String title, String description,
                String skills, String location, String experience, String status) {

}
