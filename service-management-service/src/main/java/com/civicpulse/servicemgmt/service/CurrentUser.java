package com.civicpulse.servicemgmt.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Dev-mode identity: reads X-User, X-Roles and X-Citizen-Id headers.
 *  Replace the three header reads with JWT claims when Keycloak is added. */
@Component
public class CurrentUser {

    private static final List<String> ORDER = List.of("ADMIN", "COMMISSIONER", "OFFICER", "CITIZEN");

    private HttpServletRequest request() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

    public String username() {
        String v = request().getHeader("X-User");
        return (v == null || v.isBlank()) ? "anonymous" : v.trim();
    }

    public Long citizenId() {
        String v = request().getHeader("X-Citizen-Id");
        if (v == null || v.isBlank()) return null;
        try {
            return Long.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Set<String> roles() {
        String v = request().getHeader("X-Roles");
        if (v == null || v.isBlank()) return Set.of("CITIZEN");
        return Arrays.stream(v.split(","))
                .map(s -> s.trim().toUpperCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        return roles().contains(role);
    }

    public boolean isStaff() {
        return hasRole("OFFICER") || hasRole("COMMISSIONER") || hasRole("ADMIN");
    }

    public String mainRole() {
        Set<String> r = roles();
        for (String role : ORDER) {
            if (r.contains(role)) return role;
        }
        return "UNKNOWN";
    }
}