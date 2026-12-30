package dev.jose.jcommerce.address.service;

import dev.jose.jcommerce.address.domain.Address;
import dev.jose.jcommerce.address.domain.enuns.BrazilianState;
import dev.jose.jcommerce.address.dto.AddressRequest;
import dev.jose.jcommerce.address.dto.AddressUpdateRequest;
import dev.jose.jcommerce.address.mapper.AddressMapper;
import dev.jose.jcommerce.address.repository.AddressRepository;
import dev.jose.jcommerce.exception.ResourceNotFoundException;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    private AddressService addressService;

    @BeforeEach
    void setUp() {
        addressService = new AddressService(addressRepository, userRepository, new AddressMapper());
    }

    @Test
    void createsAddressForAuthenticatedUser() {
        User user = user(UUID.randomUUID(), "client@example.com");
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.save(any(Address.class))).thenAnswer(invocation -> {
            Address address = invocation.getArgument(0);
            address.setId(UUID.randomUUID());
            return address;
        });

        var response = addressService.createAddress(user.getId(), addressRequest());

        assertEquals(user.getId(), response.userId());
        assertEquals("Casa", response.label());
        verify(addressRepository).save(any(Address.class));
    }

    @Test
    void listsOnlyAddressesOwnedByAuthenticatedUser() {
        User user = user(UUID.randomUUID(), "client@example.com");
        Address address = address(UUID.randomUUID(), user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findByUser_Id(user.getId())).thenReturn(List.of(address));

        var responses = addressService.findAddressByUser(user.getId());

        assertEquals(1, responses.size());
        assertEquals(user.getId(), responses.getFirst().userId());
        verify(addressRepository).findByUser_Id(user.getId());
    }

    @Test
    void findsAndUpdatesAddressUsingAuthenticatedOwnerId() {
        User user = user(UUID.randomUUID(), "client@example.com");
        UUID addressId = UUID.randomUUID();
        Address address = address(addressId, user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findByIdAndUser_Id(addressId, user.getId())).thenReturn(Optional.of(address));
        when(addressRepository.saveAndFlush(address)).thenReturn(address);

        var response = addressService.updateAddress(
                user.getId(),
                new AddressUpdateRequest("01001000", "Trabalho", null, null, null, null, null, null),
                addressId
        );

        assertEquals("Trabalho", response.label());
        assertEquals(user.getId(), response.userId());
        verify(addressRepository).findByIdAndUser_Id(addressId, user.getId());
    }

    @Test
    void doesNotExposeAddressOwnedByAnotherUser() {
        User authenticatedUser = user(UUID.randomUUID(), "client@example.com");
        UUID addressId = UUID.randomUUID();
        when(userRepository.findById(authenticatedUser.getId())).thenReturn(Optional.of(authenticatedUser));
        when(addressRepository.findByIdAndUser_Id(addressId, authenticatedUser.getId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> addressService.findAddress(authenticatedUser.getId(), addressId)
        );

        verify(addressRepository).findByIdAndUser_Id(addressId, authenticatedUser.getId());
    }

    @Test
    void rejectsUpdateAndDeleteWhenAddressDoesNotBelongToAuthenticatedUser() {
        User authenticatedUser = user(UUID.randomUUID(), "client@example.com");
        UUID addressId = UUID.randomUUID();
        when(userRepository.findById(authenticatedUser.getId())).thenReturn(Optional.of(authenticatedUser));
        when(addressRepository.findByIdAndUser_Id(addressId, authenticatedUser.getId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> addressService.updateAddress(
                        authenticatedUser.getId(),
                        new AddressUpdateRequest(null, "Trabalho", null, null, null, null, null, null),
                        addressId
                )
        );
        assertThrows(
                ResourceNotFoundException.class,
                () -> addressService.deleteAddress(authenticatedUser.getId(), addressId)
        );

        verify(addressRepository, never()).saveAndFlush(any());
        verify(addressRepository, never()).delete(any(Address.class));
    }

    @Test
    void rejectsOperationsWhenAuthenticatedUserCannotBeFound() {
        UUID missingUserId = UUID.randomUUID();
        when(userRepository.findById(missingUserId)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> addressService.findAddressByUser(missingUserId)
        );

        verify(addressRepository, never()).findByUser_Id(any());
    }

    @Test
    void deletesAddressAfterVerifyingOwnership() {
        User user = user(UUID.randomUUID(), "client@example.com");
        Address address = address(UUID.randomUUID(), user);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(addressRepository.findByIdAndUser_Id(address.getId(), user.getId())).thenReturn(Optional.of(address));

        addressService.deleteAddress(user.getId(), address.getId());

        verify(addressRepository).delete(address);
    }

    private static AddressRequest addressRequest() {
        return new AddressRequest("15710-000", "Casa", "Rua das Flores", "20",
                null, "Centro", "São Paulo", BrazilianState.SP);
    }

    private static User user(UUID id, String email) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        return user;
    }

    private static Address address(UUID id, User user) {
        Address address = new Address();
        address.setId(id);
        address.setLabel("Casa");
        address.setZipCode("15710000");
        address.setStreet("Rua das Flores");
        address.setNumber("20");
        address.setNeighborhood("Centro");
        address.setCity("São Paulo");
        address.setState(BrazilianState.SP);
        address.setUser(user);
        return address;
    }
}
