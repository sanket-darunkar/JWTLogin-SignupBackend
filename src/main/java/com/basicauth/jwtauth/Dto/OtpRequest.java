package com.basicauth.jwtauth.Dto;

import lombok.Data;

@Data
public class OtpRequest {
    private String email;
    private String otp;
    private String loginAs;
}
