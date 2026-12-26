package dev.jose.jcommerce.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

@Schema(name = "AddCartItemRequest", description = "Dados para adicionar um produto ao carrinho.")
public record AddCartItemRequest(
        @Schema(
                description = "Identificador do produto",
                example = "123e4567-e89b-12d3-a456-426614174000"
        )
        @NotNull(message = "O produto é obrigatório.")
        UUID productId,

        @Schema(description = "Quantidade do produto", example = "1")
        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantity
) {
}
