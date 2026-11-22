package com.civicpulse.grievance.client;

import com.civicpulse.grievance.exception.ResourceNotFoundException;
import com.civicpulse.grievance.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class CitizenClient {

    private final RestClient restClient;

    public CitizenClient(@Value("${civic.citizen-service.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public CitizenInfo getCitizen(Long citizenId) {
        try {
            return restClient.get()
                    .uri("/api/citizens/{id}", citizenId)
                    .retrieve()
                    .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                            (request, response) -> {
                                throw new ResourceNotFoundException(
                                        "Citizen " + citizenId + " is not registered. Register the citizen first.");
                            })
                    .body(CitizenInfo.class);
        } catch (ResourceAccessException e) {
            throw new ServiceUnavailableException("Citizen Service is not reachable. Is it running on port 8081?");
        }
    }

    public long countCitizens() {
        try {
            Map<?, ?> body = restClient.get().uri("/api/citizens/count").retrieve().body(Map.class);
            return body == null ? 0 : ((Number) body.get("total")).longValue();
        } catch (Exception e) {
            return -1;
        }
    }
}