package com.ecom.user.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private List<String> userRole;
    private AddressDTO address;
}