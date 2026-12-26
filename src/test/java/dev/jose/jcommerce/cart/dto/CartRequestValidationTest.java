package dev.jose.jcommerce.cart.dto;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CartRequestValidationTest {

    @Test
    void rejectsMissingProductAndNonPositiveQuantityWhenAddingItem() {
        var violations = validate(new AddCartItemRequest(null, 0));

        assertTrue(violations.containsAll(Set.of("productId", "quantity")));
    }

    @Test
    void rejectsMissingOrNonPositiveQuantityWhenUpdatingItem() {
        assertTrue(validate(new UpdateCartItemRequest(null)).contains("quantity"));
        assertTrue(validate(new UpdateCartItemRequest(-1)).contains("quantity"));
    }

    private static Set<String> validate(Object request) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());
        }
    }
}
