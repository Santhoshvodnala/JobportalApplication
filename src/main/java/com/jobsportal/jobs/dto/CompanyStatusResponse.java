package com.jobsportal.jobs.dto;

public record CompanyStatusResponse(
                boolean registered,
                Long companyId,
                Long recruiterId) {
}
