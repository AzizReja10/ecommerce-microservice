package com.ecom.user.service;

import com.ecom.user.dto.AddressDTO;
import com.ecom.user.dto.UserRequest;
import com.ecom.user.dto.UserResponse;
import com.ecom.user.entity.Address;
import com.ecom.user.entity.User;
import com.ecom.user.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    public List<UserResponse> getAllUser() {
        return userRepo.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public void createUser(UserRequest userReq) {
        User user = new User();
        user.setUserRole(Arrays.asList("USER"));
        updateUserFromRequest(user, userReq);
        userRepo.save(user);
    }

    public void createAdmin(UserRequest userReq) {
        User user = new User();
        user.setUserRole(Arrays.asList("USER", "ADMIN"));
        updateUserFromRequest(user, userReq);
        userRepo.save(user);
    }

    public Optional<UserResponse> fetchUser(Long id) {
        return userRepo.findById(id).map(this::mapToUserResponse);
    }

    public UserRequest updateUser(Long id, UserRequest newUser) {
        Optional<User> temp = userRepo.findById(id);
        if (temp.isPresent()) {
            updateUserFromRequest(temp.get(), newUser);
            userRepo.save(temp.get());
            return newUser;
        }
        return null;
    }

    private void updateUserFromRequest(User user, UserRequest userReq) {
        user.setFirstName(userReq.getFirstName());
        user.setLastName(userReq.getLastName());
        user.setEmail(userReq.getEmail());
        user.setPhone(userReq.getPhone());
        if (userReq.getAddress() != null) {
            Address address = new Address();
            address.setCity(userReq.getAddress().getCity());
            address.setState(userReq.getAddress().getState());
            address.setZipcode(userReq.getAddress().getZipcode());
            address.setCountry(userReq.getAddress().getCountry());
            address.setStreet(userReq.getAddress().getStreet());
            user.setAddress(address);
        }
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(String.valueOf(user.getId()));
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setUserRole(user.getUserRole());
        if (user.getAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setCity(user.getAddress().getCity());
            addressDTO.setState(user.getAddress().getState());
            addressDTO.setZipcode(user.getAddress().getZipcode());
            addressDTO.setStreet(user.getAddress().getStreet());
            addressDTO.setCountry(user.getAddress().getCountry());
            response.setAddress(addressDTO);
        }
        return response;
    }
}