package com.basicauth.jwtauth.Dto;

import lombok.Data;

@Data
public class SignupRequest {

    private String email;
    private String name;
    private String password;
    private String confirmPassword;
    private String phone;
    private String address;
    private String role;
}
