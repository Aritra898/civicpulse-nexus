package com.civicpulse.citizen.service;

import com.civicpulse.citizen.dto.CitizenRequest;
import com.civicpulse.citizen.dto.CitizenResponse;
import com.civicpulse.citizen.entity.Citizen;
import com.civicpulse.citizen.entity.Gender;
import com.civicpulse.citizen.exception.DuplicateResourceException;
import com.civicpulse.citizen.repository.CitizenRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitizenServiceTest {

    @Mock
    CitizenRepository repository;

    @InjectMocks
    CitizenService service;

    private CitizenRequest sampleRequest() {
        return new CitizenRequest("Ramesh Kumar", "ramesh@example.com", "9876543210",
                "123456789012", Gender.MALE, LocalDate.of(1985, 5, 10), 12, "Sector 5, Ward 12");
    }

    @Test
    void register_success_generatesCitizenCode_andMasksAadhaar() {
        when(repository.existsByEmail(any())).thenReturn(false);
        when(repository.existsByPhone(any())).thenReturn(false);
        when(repository.existsByAadhaarNumber(any())).thenReturn(false);
        when(repository.save(any(Citizen.class))).thenAnswer(inv -> {
            Citizen c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CitizenResponse res = service.register(sampleRequest());

        assertThat(res.citizenCode()).matches("CTZ-\\d{4}-000001");
        assertThat(res.maskedAadhaar()).isEqualTo("XXXX-XXXX-9012");
        assertThat(res.email()).isEqualTo("ramesh@example.com");
    }

    @Test
    void register_duplicateEmail_throwsException() {
        when(repository.existsByEmail("ramesh@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(sampleRequest()))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Email already registered");

        verify(repository, never()).save(any());
    }
}