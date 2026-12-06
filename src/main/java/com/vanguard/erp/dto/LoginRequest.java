package com.vanguard.erp.dto;

import lombok.Data;

/**
 * DTO for login requests. Requires tenantId so the system
 * knows which schema to authenticate against.
 */
@Data
public class LoginRequest {
    private String email;
    private String password;
    private String tenantId;
}
