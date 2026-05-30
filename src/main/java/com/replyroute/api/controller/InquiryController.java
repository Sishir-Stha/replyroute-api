package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.InquiryDtos;
import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.InquiryStatus;
import com.replyroute.api.enums.Priority;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.InquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class InquiryController {
    private final InquiryService inquiryService;

    @GetMapping
    public ApiResponse<List<InquiryDtos.InquiryDto>> list(
            @RequestParam(required = false) InquiryStatus status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Channel channel,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID assignedOwnerId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate
    ) {
        return ApiResponse.ok(inquiryService.list(SecurityUtils.currentUser(), status, priority, channel, departmentId, assignedOwnerId, search, fromDate, toDate));
    }

    @GetMapping("/{id}")
    public ApiResponse<InquiryDtos.InquiryDto> get(@PathVariable UUID id) {
        return ApiResponse.ok(inquiryService.get(SecurityUtils.currentUser(), id));
    }

    @PostMapping
    public ApiResponse<InquiryDtos.InquiryDto> create(@Valid @RequestBody InquiryDtos.CreateInquiryRequest request) {
        return ApiResponse.created(inquiryService.create(SecurityUtils.currentUser(), request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<InquiryDtos.InquiryDto> updateStatus(@PathVariable UUID id, @Valid @RequestBody InquiryDtos.UpdateStatusRequest request) {
        return ApiResponse.ok(inquiryService.updateStatus(SecurityUtils.currentUser(), id, request.status()));
    }

    @PostMapping("/{id}/notes")
    public ApiResponse<InquiryDtos.InquiryDto> addNote(@PathVariable UUID id, @Valid @RequestBody InquiryDtos.AddNoteRequest request) {
        return ApiResponse.ok(inquiryService.addNote(SecurityUtils.currentUser(), id, request));
    }

    @PatchMapping("/{id}/assign-owner")
    public ApiResponse<InquiryDtos.InquiryDto> assignOwner(@PathVariable UUID id, @Valid @RequestBody InquiryDtos.AssignOwnerRequest request) {
        return ApiResponse.ok(inquiryService.assignOwner(SecurityUtils.currentUser(), id, request.assignedOwnerId()));
    }

    @PatchMapping("/{id}/override-department")
    public ApiResponse<InquiryDtos.InquiryDto> overrideDepartment(@PathVariable UUID id, @Valid @RequestBody InquiryDtos.OverrideDepartmentRequest request) {
        return ApiResponse.ok(inquiryService.overrideDepartment(SecurityUtils.currentUser(), id, request.assignedDepartmentId()));
    }

    @PostMapping("/{id}/reply")
    public ApiResponse<InquiryDtos.InquiryDto> reply(@PathVariable UUID id, @Valid @RequestBody InquiryDtos.ReplyRequest request) {
        return ApiResponse.ok(inquiryService.reply(SecurityUtils.currentUser(), id, request.message()));
    }
}
