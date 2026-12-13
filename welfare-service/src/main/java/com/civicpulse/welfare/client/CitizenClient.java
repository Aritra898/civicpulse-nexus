package com.civicpulse.welfare.client;

import com.civicpulse.welfare.dto.CitizenDto;
import com.civicpulse.welfare.exception.BusinessRuleException;
import com.civicpulse.welfare.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CitizenClient {

    private final RestClient rest;

    public CitizenClient(@Value("${services.citizen-url}") String baseUrl) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
    }

    public CitizenDto getCitizen(Long citizenId) {
        var auth = (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        String token = auth.getToken().getTokenValue();
        try {
            return rest.get()
                    .uri("/api/citizens/{id}", citizenId)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(CitizenDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Citizen " + citizenId + " not found");
        } catch (RestClientException e) {
            throw new BusinessRuleException("Citizen Service unavailable, try again later");
        }
    }
}