package dev.jose.jcommerce.address.mapper;

import dev.jose.jcommerce.address.domain.Address;
import dev.jose.jcommerce.address.dto.AddressRequest;
import dev.jose.jcommerce.address.dto.AddressResponse;
import dev.jose.jcommerce.address.dto.AddressUpdateRequest;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public Address toEntity(AddressRequest addressRequest) {
        var address = new Address();

        address.setLabel(addressRequest.label());
        address.setZipCode(addressRequest.zipCode());
        address.setStreet(addressRequest.street());
        address.setNumber(addressRequest.number());
        address.setComplement(addressRequest.complement());
        address.setNeighborhood(addressRequest.neighborhood());
        address.setCity(addressRequest.city());
        address.setState(addressRequest.state());
        return address;
    }

    public void applyUpdate(AddressUpdateRequest addressRequest, Address address) {
        if (addressRequest.label() != null) address.setLabel(addressRequest.label());
        if (addressRequest.zipCode() != null) address.setZipCode(addressRequest.zipCode());
        if (addressRequest.street() != null) address.setStreet(addressRequest.street());
        if (addressRequest.number() != null) address.setNumber(addressRequest.number());
        if (addressRequest.complement() != null) address.setComplement(addressRequest.complement());
        if (addressRequest.neighborhood() != null) address.setNeighborhood(addressRequest.neighborhood());
        if (addressRequest.city() != null) address.setCity(addressRequest.city());
        if (addressRequest.state() != null) address.setState(addressRequest.state());
    }

    public AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getLabel(),
                address.getZipCode(),
                address.getStreet(),
                address.getNumber(),
                address.getComplement(),
                address.getNeighborhood(),
                address.getCity(),
                address.getState(),
                address.getUser().getId()
        );
    }
}
