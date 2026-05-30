package com.replyroute.api.dto;

import com.replyroute.api.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public final class TeamDtos {
    private TeamDtos() {
    }

    public record UserSummaryDto(
            UUID id,
            String fullName,
            String email,
            UserRole role,
            String department,
            UUID departmentId,
            boolean active
    ) {
    }

    public record UserRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            String password,
            @NotNull UserRole role,
            UUID departmentId,
            Boolean active
    ) {
    }
}
