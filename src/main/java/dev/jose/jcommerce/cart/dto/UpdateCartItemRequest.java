package dev.jose.jcommerce.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(name = "UpdateCartItemRequest", description = "Dados para atualizar a quantidade de um item do carrinho.")
public record UpdateCartItemRequest(
        @Schema(description = "Nova quantidade do produto", example = "2")
        @NotNull(message = "A quantidade é obrigatória.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantity
) {
}
