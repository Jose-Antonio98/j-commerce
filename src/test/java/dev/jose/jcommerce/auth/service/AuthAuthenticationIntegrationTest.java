package dev.jose.jcommerce.auth.service;

import dev.jose.jcommerce.auth.dto.LoginRequest;
import dev.jose.jcommerce.config.JwtConfiguration;
import dev.jose.jcommerce.config.SecurityConfig;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.domain.enums.Role;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@SpringJUnitConfig(AuthAuthenticationIntegrationTest.TestConfiguration.class)
@TestPropertySource(properties = {
        "app.security.jwt.secret-base64=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE="
})
class AuthAuthenticationIntegrationTest {

    private static final String EMAIL = "cliente@example.com";
    private static final String PASSWORD = "plainPassword";

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtDecoder jwtDecoder;

    private UUID userId;

    @BeforeEach
    void setUp() {
        reset(userRepository);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(createUser(true)));
    }

    @Test
    void authenticatesWithStoredPasswordHashAndLoadsRole() {
        Authentication result = authService.authenticate(
                new LoginRequest(" CLIENTE@EXAMPLE.COM ", PASSWORD));

        assertTrue(result.isAuthenticated());
        assertEquals(EMAIL, result.getName());
        var userDetails = assertInstanceOf(AuthenticatedUserDetails.class, result.getPrincipal());
        assertEquals(userId, userDetails.getUserId());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CUSTOMER".equals(authority.getAuthority())));
    }

    @Test
    void issuesJwtWithUserIdAsSubject() {
        String token = authService.login(new LoginRequest(EMAIL, PASSWORD));

        var jwt = jwtDecoder.decode(token);

        assertEquals(userId.toString(), jwt.getSubject());
        assertTrue(jwt.getClaimAsStringList("roles").contains("CUSTOMER"));
        assertFalse(jwt.getClaims().containsKey("email"));
    }

    @Test
    void rejectsIncorrectPassword() {
        assertThrows(BadCredentialsException.class,
                () -> authService.authenticate(new LoginRequest(EMAIL, "wrongPassword")));
    }

    @Test
    void rejectsUnknownUserWithGenericBadCredentialsResponse() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> authService.authenticate(new LoginRequest(EMAIL, PASSWORD)));
    }

    @Test
    void rejectsDisabledUser() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(createUser(false)));

        assertThrows(DisabledException.class,
                () -> authService.authenticate(new LoginRequest(EMAIL, PASSWORD)));
    }

    private User createUser(boolean active) {
        var user = new User();
        userId = UUID.randomUUID();
        user.setId(userId);
        user.setEmail(EMAIL);
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRole(Role.CUSTOMER);
        user.setActive(active);
        return user;
    }

    @Configuration
    @EnableWebSecurity
    @Import({
            JwtConfiguration.class,
            SecurityConfig.class,
            CustomUserDetailsService.class,
            AuthService.class
    })
    static class TestConfiguration {

        @Bean
        JwtTokenService jwtTokenService(JwtEncoder jwtEncoder) {
            return new JwtTokenService(jwtEncoder, Duration.ofMinutes(15));
        }

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }
    }
}
