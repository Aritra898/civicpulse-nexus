package com.civicpulse.servicemgmt.dto;

import com.civicpulse.servicemgmt.enums.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SubmitApplicationRequest(
        @NotNull Long citizenId,
        @NotBlank @Size(max = 120) String applicantName,
        @NotNull ServiceType serviceType,
        @NotEmpty Map<String, Object> formData) { }