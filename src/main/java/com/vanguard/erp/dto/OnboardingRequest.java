package com.vanguard.erp.dto;

import lombok.Data;

/**
 * DTO for the enhanced onboarding request.
 * Now includes the admin's password for automatic admin user creation.
 */
@Data
public class OnboardingRequest {
    private String companyName;
    private String adminEmail;
    private String adminName;
    private String adminPassword;
}
