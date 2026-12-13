package com.civicpulse.welfare.dto;

import java.time.LocalDate;

public record CitizenDto(Long id, String fullName, LocalDate dateOfBirth, Integer wardNumber) { }