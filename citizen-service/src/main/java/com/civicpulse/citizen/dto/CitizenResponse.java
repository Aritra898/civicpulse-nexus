package com.civicpulse.citizen.dto;

import com.civicpulse.citizen.entity.Citizen;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CitizenResponse(
        Long id,
        String citizenCode,
        String fullName,
        String email,
        String phone,
        String maskedAadhaar,
        String gender,
        LocalDate dateOfBirth,
        Integer wardNumber,
        String address,
        LocalDateTime createdAt
) {
    public static CitizenResponse from(Citizen c) {
        return new CitizenResponse(
                c.getId(),
                c.getCitizenCode(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                mask(c.getAadhaarNumber()),
                c.getGender().name(),
                c.getDateOfBirth(),
                c.getWardNumber(),
                c.getAddress(),
                c.getCreatedAt()
        );
    }

    /** 123456789012 -> XXXX-XXXX-9012 (only last 4 digits visible). */
    private static String mask(String aadhaar) {
        return "XXXX-XXXX-" + aadhaar.substring(aadhaar.length() - 4);
    }
}