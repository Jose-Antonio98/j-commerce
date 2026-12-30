package dev.jose.jcommerce.cart.controller;

import dev.jose.jcommerce.cart.dto.AddCartItemRequest;
import dev.jose.jcommerce.cart.dto.CartResponse;
import dev.jose.jcommerce.cart.dto.UpdateCartItemRequest;
import dev.jose.jcommerce.cart.service.CartService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
@Tag(name = "Carrinho", description = "Operações no carrinho do usuário autenticado.")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping()
    @Operation(summary = "Consulta o carrinho do usuário")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrinho encontrado ou vazio"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CartResponse getCart(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return cartService.getCart(AuthenticatedUserId.from(jwt));
    }

    @PostMapping
    @Operation(summary = "Adiciona um produto ao carrinho")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produto adicionado ou quantidade atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Produto ou usuário não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Produto inativo ou estoque insuficiente",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CartResponse addToCart(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody AddCartItemRequest request) {
        return cartService.addItemToCart(AuthenticatedUserId.from(jwt), request);
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Atualiza a quantidade de um item do carrinho")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quantidade atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Item não encontrado no carrinho do usuário",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Produto inativo ou estoque insuficiente",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CartResponse updateCart(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody UpdateCartItemRequest request,
                                   @PathVariable UUID itemId) {
        return cartService.updateCart(AuthenticatedUserId.from(jwt), request, itemId);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove um item do carrinho")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item removido"),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Item não encontrado no carrinho do usuário",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public CartResponse deleteItem (@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
                                    @PathVariable UUID itemId) {
        return cartService.removeItemFromCart(AuthenticatedUserId.from(jwt), itemId);
    }
}
