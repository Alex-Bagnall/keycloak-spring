package com.example.keycloakspring;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<GrantedAuthority> authorities = extractClientAuthorities(jwt);
        String principalName = extractPrincipalName(jwt);
        System.out.println("Converted JWT for user: " + principalName + " with authorities: " + authorities);
        return new JwtAuthenticationToken(jwt, authorities, principalName);
    }

    private Collection<GrantedAuthority> extractClientAuthorities(Jwt jwt) {
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("realm_access");

        if (resourceAccess == null) {
            System.out.println("No resource_access claim found in JWT");
            return Collections.emptyList();
        }

        Object rolesObj = resourceAccess.get("roles");
        if (!(rolesObj instanceof List)) {
            return Collections.emptyList();
        }

        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) rolesObj;

        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }

        List<GrantedAuthority> authorities = roles.stream()
                .map(role -> {
                    String authority = "ROLE_" + role.toUpperCase();
                    System.out.println("Extracted authority: " + authority + " from role: " + role);
                    return new SimpleGrantedAuthority(authority);
                })
                .collect(Collectors.toList());

        System.out.println("Extracted " + authorities.size() + " authorities for client bob: " + authorities);
        return authorities;
    }

    private String extractPrincipalName(Jwt jwt) {
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        if (preferredUsername != null && !preferredUsername.isEmpty()) {
            return preferredUsername;
        }

        String email = jwt.getClaimAsString("email");
        if (email != null && !email.isEmpty()) {
            return email;
        }

        return jwt.getSubject();
    }
}