package com.vanguard.erp.dto;

import lombok.Data;

/**
 * DTO for user registration (Admin adding a new user to their company).
 */
@Data
public class RegisterRequest {
    private String fullName;
    private String email;
    private String password;
    private String role;  // "ADMIN" or "USER"
}
