package dev.jose.jcommerce.address.dto;

import dev.jose.jcommerce.address.domain.enuns.BrazilianState;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddressRequestValidationTest {

    @Test
    void createRequestNormalizesZipCodeAndAcceptsValidAddress() {
        var request = new AddressRequest(
                " 15710-000 ",
                "Casa",
                "Rua das Flores",
                "20",
                null,
                "Centro",
                "São Paulo",
                BrazilianState.SP
        );

        assertEquals("15710000", request.zipCode());
        assertTrue(validate(request).isEmpty());
    }

    @Test
    void createRequestRequiresAddressFieldsAndValidZipCode() {
        var request = new AddressRequest("", "", "", "", null, "", "", null);

        var fields = fieldsWithViolations(request);

        assertTrue(fields.containsAll(Set.of(
                "zipCode", "label", "street", "number", "neighborhood", "city", "state"
        )));
    }

    @Test
    void updateRequestAllowsOmittedFieldsButRejectsBlankRequiredValuesAndInvalidZipCode() {
        var emptyUpdate = new AddressUpdateRequest(null, null, null, null, null, null, null, null);
        assertTrue(validate(emptyUpdate).isEmpty());

        var invalidUpdate = new AddressUpdateRequest(
                "123",
                " ",
                " ",
                " ",
                null,
                " ",
                " ",
                null
        );

        assertTrue(fieldsWithViolations(invalidUpdate).containsAll(Set.of(
                "zipCode", "label", "street", "number", "neighborhood", "city"
        )));
    }

    @Test
    void rejectsAddressValuesExceedingDatabaseColumnLengths() {
        var request = new AddressRequest(
                "15710000",
                "x".repeat(51),
                "Rua",
                "20",
                "x".repeat(256),
                "Centro",
                "São Paulo",
                BrazilianState.SP
        );

        assertTrue(fieldsWithViolations(request).containsAll(Set.of("label", "complement")));
    }

    private static Set<ConstraintViolation<Object>> validate(Object request) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request);
        }
    }

    private static Set<String> fieldsWithViolations(Object request) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());
        }
    }
}
