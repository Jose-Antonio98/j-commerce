package dev.jose.jcommerce.address.service;

import dev.jose.jcommerce.address.domain.Address;
import dev.jose.jcommerce.address.dto.AddressRequest;
import dev.jose.jcommerce.address.dto.AddressResponse;
import dev.jose.jcommerce.address.dto.AddressUpdateRequest;
import dev.jose.jcommerce.address.mapper.AddressMapper;
import dev.jose.jcommerce.address.repository.AddressRepository;
import dev.jose.jcommerce.exception.ResourceNotFoundException;
import dev.jose.jcommerce.users.domain.User;
import dev.jose.jcommerce.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly=true)
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    public AddressService(AddressRepository addressRepository, UserRepository userRepository, AddressMapper addressMapper) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.addressMapper = addressMapper;
    }

    @Transactional
    public AddressResponse createAddress(String authenticatedEmail, AddressRequest addressRequest) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var address = addressMapper.toEntity(addressRequest);
        address.setUser(user);

        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(String authenticatedEmail,
                                         AddressUpdateRequest addressUpdateRequest,
                                         UUID addressId) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var address = findAddressByIdAndUserId(addressId, user.getId());
        addressMapper.applyUpdate(addressUpdateRequest, address);

        return addressMapper.toResponse(addressRepository.saveAndFlush(address));
    }

    @Transactional
    public void deleteAddress(String authenticatedEmail, UUID addressId) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var address = findAddressByIdAndUserId(addressId, user.getId());
        addressRepository.delete(address);
    }

    public AddressResponse findAddress (String authenticatedEmail, UUID addressId) {
        var user = findAuthenticatedUser(authenticatedEmail);
        var address = findAddressByIdAndUserId(addressId, user.getId());
        return addressMapper.toResponse(address);
    }

    public List<AddressResponse> findAddressByUser (String authenticatedEmail) {
        var user = findAuthenticatedUser(authenticatedEmail);
        return findAddressesByUserId(user.getId()).stream().map(addressMapper::toResponse).toList();
    }


    private List<Address> findAddressesByUserId(UUID userId) {
        return addressRepository.findByUser_Id(userId);
    }

    private User findAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(ResourceNotFoundException::new);
    }

    private Address findAddressByIdAndUserId(UUID addressId, UUID userId) {
        return addressRepository.findByIdAndUser_Id(addressId, userId)
                .orElseThrow(ResourceNotFoundException::new);
    }
}
