package com.example.ERP_MANAGEMENT_SYSTEM.dto;

import com.example.ERP_MANAGEMENT_SYSTEM.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RegisterRequest(
            @NotBlank String username,
            @Email @NotBlank String email,
            @NotBlank String password) {}
    public record UserResponse(Long userId, String username, String email, User.Role role) {}
}
