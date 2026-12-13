package dev.jose.jcommerce.address.dto;

import dev.jose.jcommerce.address.domain.enuns.BrazilianState;
import dev.jose.jcommerce.util.ZipCodeNormalize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "AddressUpdateRequest", description = "Campos opcionais para atualização parcial de um endereço.")
public record AddressUpdateRequest(

        @Schema(description = "CEP", example = "15710-000")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve conter 8 dígitos.")
        String zipCode,

        @Schema(description = "Apelido do endereço", example = "Casa/Trabalho")
        @Pattern(regexp = ".*\\S.*", message = "A identificação não pode estar em branco.")
        @Size(max = 50, message = "A identificação deve ter no máximo 50 caracteres.")
        String label,

        @Schema(description = "Rua/Logradouro", example = "Rua do exemplo")
        @Pattern(regexp = ".*\\S.*", message = "O nome da rua não pode estar em branco.")
        @Size(max = 255, message = "O logradouro deve ter no máximo 255 caracteres.")
        String street,

        @Schema(description = "Número da casa", example = "20")
        @Pattern(regexp = ".*\\S.*", message = "O número da casa não pode estar em branco.")
        @Size(max = 10, message = "O número deve ter no máximo 10 caracteres.")
        String number,

        @Schema(description = "Complemento opcional", example = "Perto do condomínio X")
        @Size(max = 255, message = "O complemento deve ter no máximo 255 caracteres.")
        String complement,

        @Schema(description = "Bairro", example = "Vila dos exemplos")
        @Pattern(regexp = ".*\\S.*", message = "O nome do bairro não pode estar em branco.")
        @Size(max = 255, message = "O bairro deve ter no máximo 255 caracteres.")
        String neighborhood,

        @Schema(description = "Cidade", example = "São Paulo")
        @Pattern(regexp = ".*\\S.*", message = "A cidade não pode estar em branco.")
        @Size(max = 255, message = "A cidade deve ter no máximo 255 caracteres.")
        String city,

        @Schema(description = "Estado", example = "SP")
        BrazilianState state
) {
    public AddressUpdateRequest {
        zipCode = ZipCodeNormalize.normalizeZipCode(zipCode);
    }
}
