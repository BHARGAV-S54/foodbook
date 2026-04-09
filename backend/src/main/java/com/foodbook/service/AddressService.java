package com.foodbook.service;

import com.foodbook.exception.ResourceNotFoundException;
import com.foodbook.model.dto.address.AddressDTO;
import com.foodbook.model.dto.address.AddressRequest;
import com.foodbook.model.entity.Address;
import com.foodbook.model.entity.User;
import com.foodbook.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final AuthService authService;

    public List<AddressDTO> getUserAddresses() {
        User user = authService.getCurrentUserEntity();
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AddressDTO createAddress(AddressRequest request) {
        User user = authService.getCurrentUserEntity();

        if (request.getIsDefault() != null && request.getIsDefault()) {
            clearDefaultAddresses(user.getId());
        }

        Address address = Address.builder()
                .user(user)
                .label(request.getLabel())
                .streetAddress(request.getStreetAddress())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .build();

        address = addressRepository.save(address);
        return mapToDTO(address);
    }

    @Transactional
    public AddressDTO updateAddress(Long addressId, AddressRequest request) {
        User user = authService.getCurrentUserEntity();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Address", "id", addressId);
        }

        if (request.getIsDefault() != null && request.getIsDefault()) {
            clearDefaultAddresses(user.getId());
        }

        address.setLabel(request.getLabel());
        address.setStreetAddress(request.getStreetAddress());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setZipCode(request.getZipCode());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        if (request.getIsDefault() != null) {
            address.setIsDefault(request.getIsDefault());
        }

        address = addressRepository.save(address);
        return mapToDTO(address);
    }

    @Transactional
    public void deleteAddress(Long addressId) {
        User user = authService.getCurrentUserEntity();
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Address", "id", addressId);
        }

        addressRepository.delete(address);
    }

    private void clearDefaultAddresses(Long userId) {
        List<Address> addresses = addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        addresses.forEach(addr -> {
            addr.setIsDefault(false);
            addressRepository.save(addr);
        });
    }

    private AddressDTO mapToDTO(Address address) {
        return AddressDTO.builder()
                .id(address.getId())
                .label(address.getLabel())
                .streetAddress(address.getStreetAddress())
                .city(address.getCity())
                .state(address.getState())
                .zipCode(address.getZipCode())
                .latitude(address.getLatitude())
                .longitude(address.getLongitude())
                .isDefault(address.getIsDefault())
                .build();
    }
}
