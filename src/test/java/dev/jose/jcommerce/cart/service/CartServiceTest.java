package dev.jose.jcommerce.cart.service;

import dev.jose.jcommerce.cart.domain.Cart;
import dev.jose.jcommerce.cart.domain.CartItem;
import dev.jose.jcommerce.cart.dto.AddCartItemRequest;
import dev.jose.jcommerce.cart.dto.CartResponse;
import dev.jose.jcommerce.cart.dto.UpdateCartItemRequest;
import dev.jose.jcommerce.cart.mapper.CartMapper;
import dev.jose.jcommerce.cart.repository.CartItemRepository;
import dev.jose.jcommerce.cart.repository.CartRepository;
import dev.jose.jcommerce.catalog.domain.Product;
import dev.jose.jcommerce.catalog.exception.ProductInactiveException;
import dev.jose.jcommerce.catalog.repository.ProductRepository;
import dev.jose.jcommerce.exception.InsufficientStockException;
import dev.jose.jcommerce.exception.ResourceNotFoundException;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    private static final String EMAIL = "client@example.com";

    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CartMapper cartMapper;

    private final UUID userId = UUID.randomUUID();
    private final UUID cartId = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();
    private final User user = new User();
    private final Cart cart = new Cart();
    private final Product product = new Product();
    private final CartResponse response = new CartResponse(cartId, List.of(), BigDecimal.ZERO);
    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(
                cartItemRepository, cartRepository, userRepository, productRepository, cartMapper);
        user.setId(userId);
        user.setEmail(EMAIL);
        cart.setId(cartId);
        cart.setUser(user);
        product.setId(productId);
        product.setActive(true);
        product.setQuantity(10);
        product.setPrice(BigDecimal.TEN);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
    }

    @Test
    void returnsEmptyCartWhenAuthenticatedUserHasNoCart() {
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.empty());

        var result = cartService.getCart(userId);

        assertEquals(new CartResponse(null, List.of(), BigDecimal.ZERO), result);
    }

    @Test
    void createsCartAndAddsProductForAuthenticatedUser() {
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCart_IdAndProduct_Id(cartId, productId)).thenReturn(Optional.empty());
        when(cartItemRepository.findAllByCart_Id(cartId)).thenReturn(List.of());
        when(cartMapper.toResponse(cart, List.of())).thenReturn(response);

        var result = cartService.addItemToCart(userId, new AddCartItemRequest(productId, 2));

        assertEquals(response, result);
        verify(cartRepository).save(any(Cart.class));
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void incrementsQuantityWhenProductAlreadyExistsInCart() {
        var item = cartItem(3);
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.of(cart));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCart_IdAndProduct_Id(cartId, productId)).thenReturn(Optional.of(item));
        when(cartItemRepository.findAllByCart_Id(cartId)).thenReturn(List.of(item));
        when(cartMapper.toResponse(cart, List.of(item))).thenReturn(response);

        cartService.addItemToCart(userId, new AddCartItemRequest(productId, 2));

        assertEquals(5, item.getQuantity());
        verify(cartItemRepository).save(item);
    }

    @Test
    void rejectsAddWhenRequestedQuantityExceedsStock() {
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.of(cart));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class,
                () -> cartService.addItemToCart(userId, new AddCartItemRequest(productId, 11)));

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void rejectsInactiveProduct() {
        product.setActive(false);
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.of(cart));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThrows(ProductInactiveException.class,
                () -> cartService.addItemToCart(userId, new AddCartItemRequest(productId, 1)));

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void rejectsUpdatingAnItemOutsideAuthenticatedUsersCart() {
        UUID itemId = UUID.randomUUID();
        when(cartRepository.findByUser_Id(userId)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndCart_Id(itemId, cartId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> cartService.updateCart(userId, new UpdateCartItemRequest(2), itemId));

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    private CartItem cartItem(int quantity) {
        var item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        return item;
    }
}
