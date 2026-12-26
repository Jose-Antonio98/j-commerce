package dev.jose.jcommerce.cart.mapper;

import dev.jose.jcommerce.cart.domain.Cart;
import dev.jose.jcommerce.cart.domain.CartItem;
import dev.jose.jcommerce.cart.dto.CartItemResponse;
import dev.jose.jcommerce.cart.dto.CartResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CartMapper {

    public CartItemResponse toItemResponse(CartItem cartItem) {
        var product = cartItem.getProduct();
        var subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return new CartItemResponse(
                cartItem.getId(),
                product.getId(),
                product.getName(),
                product.getPrice(),
                cartItem.getQuantity(),
                subtotal
        );
    }

    public CartResponse toResponse(Cart cart, List<CartItem> cartItems) {
        var itemResponses = cartItems.stream()
                .map(this::toItemResponse)
                .toList();

        var total = itemResponses.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                itemResponses,
                total
        );
    }
}
