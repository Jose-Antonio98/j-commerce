package dev.jose.jcommerce.cart.repository;

import dev.jose.jcommerce.cart.domain.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    Optional<CartItem> findByCart_IdAndProduct_Id(UUID cartId, UUID productId);

    @EntityGraph(attributePaths = "product")
    List<CartItem> findAllByCart_Id(UUID cartId);

    Optional<CartItem> findByIdAndCart_Id(UUID itemId, UUID cartId);
}
