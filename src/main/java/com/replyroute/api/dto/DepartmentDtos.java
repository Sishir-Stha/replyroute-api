package com.replyroute.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.UUID;

public final class DepartmentDtos {
    private DepartmentDtos() {
    }

    public record DepartmentDto(
            UUID id,
            String name,
            String description,
            boolean active,
            int slaMinutes,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record DepartmentRequest(
            @NotBlank String name,
            String description,
            @Min(1) int slaMinutes,
            Boolean active
    ) {
    }
}
