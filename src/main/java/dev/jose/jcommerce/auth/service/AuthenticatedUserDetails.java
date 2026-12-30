package dev.jose.jcommerce.auth.service;

import dev.jose.jcommerce.users.domain.enums.Role;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import java.util.UUID;

public final class AuthenticatedUserDetails extends User {

    private final UUID userId;

    public AuthenticatedUserDetails(UUID userId, String email, String passwordHash, Role role, boolean active) {
        super(email, passwordHash, active, true, true, true,
                AuthorityUtils.createAuthorityList("ROLE_" + role.name()));
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
