package dev.jose.jcommerce.cart.service;

import dev.jose.jcommerce.cart.domain.Cart;
import dev.jose.jcommerce.cart.domain.CartItem;
import dev.jose.jcommerce.cart.dto.AddCartItemRequest;
import dev.jose.jcommerce.cart.dto.CartResponse;
import dev.jose.jcommerce.cart.dto.UpdateCartItemRequest;
import dev.jose.jcommerce.cart.mapper.CartMapper;
import dev.jose.jcommerce.cart.repository.CartItemRepository;
import dev.jose.jcommerce.cart.repository.CartRepository;
import dev.jose.jcommerce.catalog.exception.ProductInactiveException;
import dev.jose.jcommerce.catalog.repository.ProductRepository;
import dev.jose.jcommerce.exception.InsufficientStockException;
import dev.jose.jcommerce.exception.ResourceNotFoundException;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    public CartService(CartItemRepository cartItemRepository,
                       CartRepository cartRepository,
                       UserRepository userRepository,
                       ProductRepository productRepository,
                       CartMapper cartMapper) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.cartMapper = cartMapper;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String authenticatedEmail) {
        var user = findAuthenticatedUser(authenticatedEmail);

        return cartRepository.findByUser_Id(user.getId())
                .map(cart -> {
                    var  cartItems = cartItemRepository.findAllByCart_Id(cart.getId());
                    return cartMapper.toResponse(cart, cartItems);
                })
                .orElseGet(() -> new CartResponse(null, List.of(), BigDecimal.ZERO));
    }

    @Transactional
    public CartResponse addItemToCart(String authenticatedEmail, AddCartItemRequest request) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var cart = getOrCreateCart(user);

        addProduct(request.productId(), cart, request);

        var  cartItems = cartItemRepository.findAllByCart_Id(cart.getId());
        return cartMapper.toResponse(cart, cartItems);
    }

    @Transactional
    public CartResponse updateCart(String authenticatedEmail, UpdateCartItemRequest request, UUID itemId) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var cart = cartRepository.findByUser_Id(user.getId()).orElseThrow(ResourceNotFoundException::new);

        updateProduct(itemId, cart, request);

        var cartItems = cartItemRepository.findAllByCart_Id(cart.getId());
        return cartMapper.toResponse(cart, cartItems);
    }

    @Transactional
    public CartResponse removeItemFromCart(String authenticatedEmail, UUID itemId) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var item = cartRepository.findByUser_Id(user.getId()).orElseThrow(ResourceNotFoundException::new);

        removeProduct(itemId, item);

        var  cartItems = cartItemRepository.findAllByCart_Id(item.getId());
        return cartMapper.toResponse(item, cartItems);
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser_Id(user.getId())
                .orElseGet(() -> {
                    var cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    private User findAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(ResourceNotFoundException::new);
    }

    private CartItem addProduct(UUID productId, Cart cart, AddCartItemRequest request) {
        var product = productRepository.findById(productId).orElseThrow(ResourceNotFoundException::new);

        if (!Boolean.TRUE.equals(product.getActive())) {
           throw new ProductInactiveException();
        }

        var existingItem = cartItemRepository
                .findByCart_IdAndProduct_Id(cart.getId(), product.getId());

        long newQuantity = existingItem.map(item -> (long) item.getQuantity() + request.quantity())
                .orElse((long) request.quantity());

        if (newQuantity > product.getQuantity()) {
            throw new InsufficientStockException();
        }

        var item = existingItem.orElseGet(() -> {
            var newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            return newItem;
        });

        item.setQuantity(Math.toIntExact(newQuantity));
        return cartItemRepository.save(item);
    }

    private CartItem updateProduct(UUID itemId, Cart cart, UpdateCartItemRequest request) {
        var item = cartItemRepository.findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(ResourceNotFoundException::new);

        var product = item.getProduct();

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new ProductInactiveException();
        }

        if (request.quantity() > product.getQuantity()) {
            throw new InsufficientStockException();
        }

        item.setQuantity(request.quantity());
        return cartItemRepository.save(item);
    }

    private void removeProduct(UUID itemId, Cart cart) {
        var item = cartItemRepository.findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(ResourceNotFoundException::new);

        cartItemRepository.delete(item);
    }
}
