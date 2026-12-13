package dev.jose.jcommerce.address.dto;

import dev.jose.jcommerce.address.domain.enuns.BrazilianState;
import dev.jose.jcommerce.util.ZipCodeNormalize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "AddressRequest", description = "Dados para cadastrar um endereço.")
public record AddressRequest (

        @Schema(description = "CEP", example = "15710-000")
        @NotBlank(message = "O CEP é obrigatório.")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve conter 8 dígitos.")
        String zipCode,

        @Schema(description = "Apelido do endereço", example = "Casa/Trabalho")
        @NotBlank(message = "A identificação é obrigatória.")
        @Size(max = 50, message = "A identificação deve ter no máximo 50 caracteres.")
        String label,

        @Schema(description = "Rua/Logradouro", example = "Rua do exemplo")
        @NotBlank(message = "O nome da rua é obrigatório.")
        @Size(max = 255, message = "O logradouro deve ter no máximo 255 caracteres.")
        String street,

        @Schema(description = "Número da casa", example = "20")
        @NotBlank(message = "O número da casa é obrigatório.")
        @Size(max = 10, message = "O número deve ter no máximo 10 caracteres.")
        String number,

        @Schema(description = "Complemento opcional", example = "Perto do condomínio X")
        @Size(max = 255, message = "O complemento deve ter no máximo 255 caracteres.")
        String complement,

        @Schema(description = "Bairro", example = "Vila dos exemplos")
        @NotBlank(message = "O nome do bairro é obrigatório.")
        @Size(max = 255, message = "O bairro deve ter no máximo 255 caracteres.")
        String neighborhood,

        @Schema(description = "Cidade", example = "São Paulo")
        @NotBlank(message = "A cidade é obrigatória.")
        @Size(max = 255, message = "A cidade deve ter no máximo 255 caracteres.")
        String city,

        @Schema(description = "Estado", example = "SP")
        @NotNull(message = "O estado é obrigatório.")
        BrazilianState state
) {
    public AddressRequest {
        zipCode = ZipCodeNormalize.normalizeZipCode(zipCode);
    }
}
