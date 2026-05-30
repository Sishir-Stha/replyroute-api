package com.replyroute.api.dto;

import com.replyroute.api.enums.FormStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class FormDtos {
    private FormDtos() {
    }

    public record InquiryFormDto(
            UUID id,
            String title,
            String slug,
            String description,
            UUID departmentId,
            String department,
            String inquiryType,
            FormStatus status,
            String fields,
            UUID createdByUserId,
            String createdBy,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record InquiryFormRequest(
            @NotBlank String title,
            @NotBlank String slug,
            String description,
            @NotNull UUID departmentId,
            @NotBlank String inquiryType,
            @NotBlank String fields,
            FormStatus status
    ) {
    }

    public record PublicFormDto(
            String title,
            String slug,
            String description,
            String inquiryType,
            String fields
    ) {
    }

    public record PublicFormSubmissionRequest(
            Map<String, Object> fields,
            String customerName,
            String customerEmail,
            String customerPhone,
            String customerCompanyName,
            @NotBlank String message,
            PriorityOverride priority
    ) {
    }

    public enum PriorityOverride {
        LOW,
        MEDIUM,
        HIGH,
        URGENT
    }

    public record PublicFormSubmissionResponse(
            UUID inquiryId,
            UUID routedDepartmentId,
            String routedDepartment,
            String message
    ) {
    }
}
