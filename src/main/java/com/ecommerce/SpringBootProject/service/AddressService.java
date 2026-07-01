package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.model.User;
import com.ecommerce.SpringBootProject.payload.AddressDto;

import java.util.List;

public interface AddressService {
    AddressDto createAddress(AddressDto addressDto, User user);


    List<AddressDto> getAddresses();

    AddressDto getAddressById(Long addressId);



    List<AddressDto> getUserAddresses(User user);


    AddressDto UpdateAddress(Long addressId, AddressDto addressDto);

    String deleteAddress(Long addressId);
}
