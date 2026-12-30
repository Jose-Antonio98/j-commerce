package dev.jose.jcommerce.address.controller;

import dev.jose.jcommerce.address.dto.AddressRequest;
import dev.jose.jcommerce.address.dto.AddressResponse;
import dev.jose.jcommerce.address.dto.AddressUpdateRequest;
import dev.jose.jcommerce.address.service.AddressService;
import dev.jose.jcommerce.auth.service.AuthenticatedUserId;
import dev.jose.jcommerce.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/addresses")
@Tag(name = "Endereços", description = "Operações sobre endereços do cliente autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class AddressController {

    private final AddressService addressService;

    public  AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um endereço para o cliente autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Endereço cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Usuário autenticado não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressResponse createAddress(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddressRequest request) {
        return addressService.createAddress(AuthenticatedUserId.from(jwt), request);
    }

    @PatchMapping("/{addressId}")
    @Operation(summary = "Atualiza parcialmente um endereço próprio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Endereço atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Endereço não encontrado para este usuário",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressResponse updateAddress(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddressUpdateRequest request,
            @Parameter(description = "ID do endereço", example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID addressId) {
        return addressService.updateAddress(AuthenticatedUserId.from(jwt), request, addressId);
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um endereço próprio")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Endereço excluído"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Endereço não encontrado para este usuário",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void deleteAddress(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "ID do endereço", example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID addressId) {
        addressService.deleteAddress(AuthenticatedUserId.from(jwt), addressId);
    }

    @GetMapping("/{addressId}")
    @Operation(summary = "Busca um endereço próprio pelo ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Endereço encontrado"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Endereço não encontrado para este usuário",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public AddressResponse findAddress(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Parameter(description = "ID do endereço", example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID addressId) {
        return addressService.findAddress(AuthenticatedUserId.from(jwt), addressId);
    }

    @GetMapping
    @Operation(summary = "Lista os endereços do cliente autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de endereços"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido"),
            @ApiResponse(responseCode = "404", description = "Usuário autenticado não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<AddressResponse> findAddresses(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return addressService.findAddressByUser(AuthenticatedUserId.from(jwt));
    }
}
