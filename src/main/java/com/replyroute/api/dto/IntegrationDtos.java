package com.replyroute.api.dto;

import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.enums.IntegrationStatus;

import java.time.Instant;
import java.util.UUID;

public final class IntegrationDtos {
    private IntegrationDtos() {
    }

    public record IntegrationDto(
            UUID id,
            IntegrationProvider provider,
            String displayName,
            String externalAccountId,
            IntegrationStatus status,
            String metadata,
            Instant tokenExpiresAt,
            Instant createdAt,
            Instant updatedAt
    ) {
    }
}
