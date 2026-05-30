package com.replyroute.api.dto;

import com.replyroute.api.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class RoutingDtos {
    private RoutingDtos() {
    }

    public record RoutingRuleDto(
            UUID id,
            String name,
            String description,
            List<String> keywords,
            UUID targetDepartmentId,
            String targetDepartment,
            Priority priority,
            boolean active,
            int sortOrder,
            String routingReason,
            String nextAction,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record RoutingRuleRequest(
            @NotBlank String name,
            String description,
            @NotEmpty List<String> keywords,
            @NotNull UUID targetDepartmentId,
            @NotNull Priority priority,
            Boolean active,
            Integer sortOrder,
            String routingReason,
            String nextAction
    ) {
    }

    public record RoutingDecisionDto(
            UUID routedDepartmentId,
            String routedDepartment,
            Priority priority,
            UUID matchedRuleId,
            String matchedRule,
            List<String> matchedKeywords,
            int confidence,
            String routingReason,
            String nextAction
    ) {
    }
}
