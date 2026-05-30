package com.replyroute.api.dto;

import com.replyroute.api.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {
    }

    public record LoginResponse(
            String token,
            UserDto user
    ) {
    }

    public record UserDto(
            UUID id,
            String fullName,
            String email,
            UserRole role,
            String department,
            UUID departmentId,
            String company,
            UUID companyId
    ) {
    }
}
