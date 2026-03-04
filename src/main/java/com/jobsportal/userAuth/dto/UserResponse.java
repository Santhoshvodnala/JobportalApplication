package com.jobsportal.userAuth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UserResponse(
        @JsonProperty("id") long id,
        @JsonProperty("email") String email,
        @JsonProperty("role") String role,
        @JsonProperty("fullName") String fullName,
        @JsonProperty("countryCode") String countryCode,
        @JsonProperty("phone") String phone,
        @JsonProperty("address") String address) {
}
