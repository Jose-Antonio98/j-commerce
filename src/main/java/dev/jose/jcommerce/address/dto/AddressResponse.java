package dev.jose.jcommerce.address.dto;

import dev.jose.jcommerce.address.domain.enuns.BrazilianState;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(name = "AddressResponse", description = "Endereço pertencente ao cliente autenticado.")
public record AddressResponse(

        @Schema(description = "Identificador do endereço", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID id,
        @Schema(description = "Apelido do endereço", example = "Casa")
        String label,
        @Schema(description = "CEP do usuário", example = "15710000")
        String zipCode,
        @Schema(description = "Rua/logradouro", example = "Rua do exemplo")
        String street,
        @Schema(description = "Número da casa", example = "20")
        String number,
        @Schema(description = "Complemento", example = "Perto do condomínio X")
        String complement,
        @Schema(description = "Bairro", example = "Vila dos exemplos")
        String neighborhood,
        @Schema(description = "Cidade", example = "São Paulo")
        String city,
        @Schema(description = "Estado", example = "SP")
        BrazilianState state,
        @Schema(description = "ID do usuário associado", example = "123e4567-e89b-12d3-a456-426614174000")
        UUID userId
) {
}
