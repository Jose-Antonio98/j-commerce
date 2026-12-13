package dev.jose.jcommerce.address.repository;

import dev.jose.jcommerce.address.domain.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {

    Optional<Address> findByIdAndUser_Id(UUID addressId, UUID userId);
    List<Address> findByUser_Id(UUID userId);
}
