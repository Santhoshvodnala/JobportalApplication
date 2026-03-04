
package com.jobsportal.jobs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CompanyRequest(
        @NotBlank(message = "Company name is required") String companyName,

        @NotBlank(message = "Industry is required") String industry,

        @NotBlank(message = "Location is required") String location) {
}
