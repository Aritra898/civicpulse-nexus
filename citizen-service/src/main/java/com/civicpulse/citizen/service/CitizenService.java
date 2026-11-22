package com.civicpulse.citizen.service;

import com.civicpulse.citizen.dto.CitizenRequest;
import com.civicpulse.citizen.dto.CitizenResponse;
import com.civicpulse.citizen.entity.Citizen;
import com.civicpulse.citizen.exception.DuplicateResourceException;
import com.civicpulse.citizen.exception.ResourceNotFoundException;
import com.civicpulse.citizen.repository.CitizenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class CitizenService {

    private final CitizenRepository repository;

    public CitizenService(CitizenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CitizenResponse register(CitizenRequest req) {
        if (repository.existsByEmail(req.email())) {
            throw new DuplicateResourceException("Email already registered: " + req.email());
        }
        if (repository.existsByPhone(req.phone())) {
            throw new DuplicateResourceException("Phone already registered: " + req.phone());
        }
        if (repository.existsByAadhaarNumber(req.aadhaarNumber())) {
            throw new DuplicateResourceException("Aadhaar already registered");
        }

        Citizen c = new Citizen();
        c.setFullName(req.fullName().trim());
        c.setEmail(req.email().toLowerCase().trim());
        c.setPhone(req.phone());
        c.setAadhaarNumber(req.aadhaarNumber());
        c.setGender(req.gender());
        c.setDateOfBirth(req.dateOfBirth());
        c.setWardNumber(req.wardNumber());
        c.setAddress(req.address().trim());
        c.setCitizenCode("TMP-" + UUID.randomUUID().toString().substring(0, 8));

        Citizen saved = repository.save(c);

        saved.setCitizenCode(String.format("CTZ-%d-%06d", Year.now().getValue(), saved.getId()));

        return CitizenResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public CitizenResponse getById(Long id) {
        return CitizenResponse.from(findEntity(id));
    }

    @Transactional(readOnly = true)
    public CitizenResponse getByCode(String code) {
        Citizen c = repository.findByCitizenCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Citizen not found: " + code));
        return CitizenResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<CitizenResponse> search(Integer ward, String name) {
        List<Citizen> list;
        if (ward != null) {
            list = repository.findByWardNumber(ward);
        } else if (name != null && !name.isBlank()) {
            list = repository.findByFullNameContainingIgnoreCase(name);
        } else {
            list = repository.findAll();
        }
        return list.stream().map(CitizenResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    private Citizen findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Citizen not found with id " + id));
    }
}