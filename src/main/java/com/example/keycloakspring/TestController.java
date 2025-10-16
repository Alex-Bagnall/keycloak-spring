package com.example.keycloakspring;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TestController {

    @GetMapping("/public/hello")
    public String publicEndpoint() {
        return "Hello! This is a public endpoint - no authentication required.";
    }

    @GetMapping("/user")
    public Map<String, Object> user(@AuthenticationPrincipal OidcUser oidcUser) {
        Map<String, Object> response = new HashMap<>();
        response.put("name", oidcUser.getFullName());
        response.put("email", oidcUser.getEmail());
        response.put("username", oidcUser.getPreferredUsername());
        response.put("claims", oidcUser.getClaims());
        return response;
    }

    @GetMapping("/admin")
    public String admin(@AuthenticationPrincipal OidcUser oidcUser) {
        return "Hello Admin: " + oidcUser.getPreferredUsername();
    }

    @GetMapping("/retailer")
    @PreAuthorize("hasRole('RETAILER')")
    public String retailer() {
        return "Hello retailer: ";
    }

    @GetMapping("/consumer")
    @PreAuthorize("hasRole('CONSUMER')")
    public String consumer() {
        return "Hello consumer: ";
    }

    @GetMapping("/api/secure")
    public Map<String, Object> secureApi(@AuthenticationPrincipal Jwt jwt) {
        Map<String, Object> response = new HashMap<>();
        response.put("subject", jwt.getSubject());
        response.put("claims", jwt.getClaims());
        return response;
    }
}