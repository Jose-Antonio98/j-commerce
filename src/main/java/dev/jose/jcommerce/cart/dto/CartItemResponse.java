package dev.jose.jcommerce.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "CartItemResponse", description = "Item pertencente ao carrinho.")
public record CartItemResponse(
        @Schema(description = "Identificador do item", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,

        @Schema(description = "Identificador do produto", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID productId,

        @Schema(description = "Nome do produto", example = "Cafeteira")
        String productName,

        @Schema(description = "Preço unitário atual do produto", example = "129.90")
        BigDecimal unitPrice,

        @Schema(description = "Quantidade selecionada", example = "2")
        Integer quantity,

        @Schema(description = "Subtotal do item", example = "259.80")
        BigDecimal subtotal
) {
}
