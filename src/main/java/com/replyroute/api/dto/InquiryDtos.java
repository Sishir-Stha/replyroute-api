package com.replyroute.api.dto;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class InquiryDtos {
    private InquiryDtos() {
    }

    public record InquiryDto(
            UUID id,
            String customerName,
            String customerEmail,
            String customerPhone,
            String customerCompanyName,
            String message,
            Channel channel,
            String category,
            Priority priority,
            UUID routedDepartmentId,
            String routedDepartment,
            UUID assignedDepartmentId,
            String assignedDepartment,
            UUID assignedOwnerId,
            String assignedOwner,
            InquiryStatus status,
            String sourcePage,
            String leadSource,
            UUID matchedRuleId,
            String matchedRule,
            List<String> matchedKeywords,
            int confidence,
            String routingReason,
            String nextAction,
            boolean routingOverridden,
            Instant slaDeadline,
            Instant firstResponseAt,
            Instant lastResponseAt,
            Instant resolvedAt,
            String externalConversationId,
            String externalMessageId,
            String externalSenderId,
            Instant createdAt,
            Instant updatedAt,
            List<InquiryNoteDto> notes,
            List<InquiryTimelineDto> timeline
    ) {
    }

    public record InquiryNoteDto(
            UUID id,
            UUID authorUserId,
            String authorName,
            String note,
            boolean internal,
            Instant createdAt
    ) {
    }

    public record InquiryTimelineDto(
            UUID id,
            UUID actorUserId,
            String actorName,
            String eventType,
            String description,
            Instant createdAt
    ) {
    }

    public record CreateInquiryRequest(
            @NotBlank String customerName,
            String customerEmail,
            String customerPhone,
            String customerCompanyName,
            @NotBlank String message,
            @NotNull Channel channel,
            String category,
            String sourcePage,
            String leadSource
    ) {
    }

    public record UpdateStatusRequest(@NotNull InquiryStatus status) {
    }

    public record AddNoteRequest(@NotBlank String note, Boolean internal) {
    }

    public record AssignOwnerRequest(@NotNull UUID assignedOwnerId) {
    }

    public record OverrideDepartmentRequest(@NotNull UUID assignedDepartmentId) {
    }

    public record ReplyRequest(@NotBlank String message) {
    }
}
