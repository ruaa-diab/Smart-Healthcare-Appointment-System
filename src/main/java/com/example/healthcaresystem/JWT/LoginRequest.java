package com.example.healthcaresystem.JWT;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}
