package dev.jose.jcommerce.auth.service;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

public final class AuthenticatedUserId {

    private AuthenticatedUserId() {
    }

    public static UUID from(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
