package dev.jose.jcommerce.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Schema(name = "CartResponse", description = "Carrinho do usuário autenticado.")
public record CartResponse(
        @Schema(description = "Identificador do carrinho", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Itens adicionados ao carrinho")
        List<CartItemResponse> items,

        @Schema(description = "Valor total do carrinho", example = "259.80")
        BigDecimal total
) {
}
