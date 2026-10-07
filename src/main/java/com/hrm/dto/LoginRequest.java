package com.hrm.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String identifier;
    private String password;
    public String getLoginIdentifier() {
        return identifier != null ? identifier : email;
    }
}