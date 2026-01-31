package com.basicauth.jwtauth.Dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String email;
    private String password;
    private String loginAs; // STUDENT or ADMIN

}
