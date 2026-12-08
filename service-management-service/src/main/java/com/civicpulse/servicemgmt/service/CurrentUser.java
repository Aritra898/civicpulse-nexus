package com.civicpulse.servicemgmt.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.List;

/** Reads who is calling from the validated Keycloak JWT. */
@Component
public class CurrentUser {

    private static final List<String> ORDER = List.of("ADMIN", "COMMISSIONER", "OFFICER", "CITIZEN");

    private Authentication auth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private Jwt jwt() {
        Authentication a = auth();
        if (a != null && a.getPrincipal() instanceof Jwt j) return j;
        return null;
    }

    public String username() {
        Jwt j = jwt();
        if (j == null) return "anonymous";
        String name = j.getClaimAsString("preferred_username");
        return name != null ? name : j.getSubject();
    }

    /** Keycloak user attribute 'citizen_id', mapped into the token. */
    public Long citizenId() {
        Jwt j = jwt();
        if (j == null) return null;
        Object v = j.getClaim("citizen_id");
        if (v == null) return null;
        try {
            return Long.valueOf(v.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean hasRole(String role) {
        Authentication a = auth();
        if (a == null) return false;
        return a.getAuthorities().stream()
                .anyMatch(x -> x.getAuthority().equals("ROLE_" + role));
    }

    public boolean isStaff() {
        return hasRole("OFFICER") || hasRole("COMMISSIONER") || hasRole("ADMIN");
    }

    public String mainRole() {
        for (String r : ORDER) {
            if (hasRole(r)) return r;
        }
        return "UNKNOWN";
    }
}