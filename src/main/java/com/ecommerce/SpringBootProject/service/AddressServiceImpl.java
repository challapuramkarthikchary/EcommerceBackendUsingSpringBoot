package com.ecommerce.SpringBootProject.service;

import com.ecommerce.SpringBootProject.Exceptions.ResourceNotFoundException;
import com.ecommerce.SpringBootProject.Repository.AddressRepository;
import com.ecommerce.SpringBootProject.Repository.UserRepository.UserRepository;
import com.ecommerce.SpringBootProject.model.Address;
import com.ecommerce.SpringBootProject.model.User;
import com.ecommerce.SpringBootProject.payload.AddressDto;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.ModelMap;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public AddressDto createAddress(AddressDto addressDto, User user) {
        Address address = modelMapper.map(addressDto,Address.class);
        address.setAddressId(null);
        List<Address> addressList = user.getAddresses();
        addressList.add(address);
        user.setAddresses(addressList);

        address.setUser(user);
        Address savedAddress = addressRepository.save(address);

        return modelMapper.map(savedAddress,AddressDto.class);

    }

    @Override
    public List<AddressDto> getAddresses() {
        List<Address> addresses = addressRepository.findAll();
        return addresses.stream().map(address -> modelMapper.map(address,AddressDto.class)).collect(Collectors.toList());
    }

    @Override
    public AddressDto getAddressById(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("Address","AddressId",addressId));

        return modelMapper.map(address,AddressDto.class);

    }

    @Override
    public List<AddressDto> getUserAddresses(User user) {
        List<Address> addresses = user.getAddresses();
        return addresses.stream().map(address
                -> modelMapper.map(address,AddressDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public AddressDto UpdateAddress(Long addressId, AddressDto addressDto) {

        Address addressFromDatabase = addressRepository.findById(addressId)
                .orElseThrow(()->new ResourceNotFoundException("Address","AddressId",addressId));

        addressFromDatabase.setCity(addressDto.getCity());
        addressFromDatabase.setState(addressDto.getState());
        addressFromDatabase.setPincode(addressDto.getPincode());
        addressFromDatabase.setCountry(addressDto.getCountry());
        addressFromDatabase.setStreet(addressDto.getStreet());
        addressFromDatabase.setBuildingName(addressDto.getBuildingName());

        Address updatedAddress = addressRepository.save(addressFromDatabase);
        User user = addressFromDatabase.getUser();
        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        user.getAddresses().add(updatedAddress);
        userRepository.save(user);
        return modelMapper.map(updatedAddress,AddressDto.class);

    }

    @Override
    public String deleteAddress(Long addressId) {
        Address addressfromDatabase = addressRepository.findById(addressId)
                .orElseThrow(()-> new ResourceNotFoundException("address","addressId",addressId));

        User user = addressfromDatabase.getUser();
        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        userRepository.save(user);

        addressRepository.delete(addressfromDatabase);

        return "Address deleted Successfully with AddressId: "+addressId;

    }


}
