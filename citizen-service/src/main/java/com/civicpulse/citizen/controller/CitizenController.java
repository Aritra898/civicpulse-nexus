package com.civicpulse.citizen.controller;

import com.civicpulse.citizen.dto.CitizenRequest;
import com.civicpulse.citizen.dto.CitizenResponse;
import com.civicpulse.citizen.service.CitizenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citizens")
public class CitizenController {

    private final CitizenService service;

    public CitizenController(CitizenService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CitizenResponse register(@Valid @RequestBody CitizenRequest request) {
        return service.register(request);
    }

    @GetMapping("/{id}")
    public CitizenResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/code/{code}")
    public CitizenResponse getByCode(@PathVariable String code) {
        return service.getByCode(code);
    }

    @GetMapping
    public List<CitizenResponse> search(@RequestParam(required = false) Integer ward,
                                        @RequestParam(required = false) String name) {
        return service.search(ward, name);
    }

    @GetMapping("/count")
    public Map<String, Long> count() {
        return Map.of("total", service.count());
    }
}