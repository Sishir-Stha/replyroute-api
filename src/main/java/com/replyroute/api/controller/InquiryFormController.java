package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.FormDtos;
import com.replyroute.api.security.SecurityUtils;
import com.replyroute.api.service.InquiryFormService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inquiry-forms")
@RequiredArgsConstructor
public class InquiryFormController {
    private final InquiryFormService inquiryFormService;

    @GetMapping
    public ApiResponse<List<FormDtos.InquiryFormDto>> list() {
        return ApiResponse.ok(inquiryFormService.list(SecurityUtils.currentUser()));
    }

    @PostMapping
    public ApiResponse<FormDtos.InquiryFormDto> create(@Valid @RequestBody FormDtos.InquiryFormRequest request) {
        return ApiResponse.created(inquiryFormService.create(SecurityUtils.currentUser(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<FormDtos.InquiryFormDto> update(@PathVariable UUID id, @Valid @RequestBody FormDtos.InquiryFormRequest request) {
        return ApiResponse.ok(inquiryFormService.update(SecurityUtils.currentUser(), id, request));
    }

    @PatchMapping("/{id}/publish")
    public ApiResponse<FormDtos.InquiryFormDto> publish(@PathVariable UUID id) {
        return ApiResponse.ok(inquiryFormService.publish(SecurityUtils.currentUser(), id));
    }

    @PatchMapping("/{id}/unpublish")
    public ApiResponse<FormDtos.InquiryFormDto> unpublish(@PathVariable UUID id) {
        return ApiResponse.ok(inquiryFormService.unpublish(SecurityUtils.currentUser(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        inquiryFormService.delete(SecurityUtils.currentUser(), id);
        return ApiResponse.ok(null);
    }
}
