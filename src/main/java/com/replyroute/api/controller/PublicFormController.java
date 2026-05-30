package com.replyroute.api.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.dto.FormDtos;
import com.replyroute.api.service.InquiryFormService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/forms")
@RequiredArgsConstructor
public class PublicFormController {
    private final InquiryFormService inquiryFormService;

    @GetMapping("/{slug}")
    public ApiResponse<FormDtos.PublicFormDto> get(@PathVariable String slug) {
        return ApiResponse.ok(inquiryFormService.publicForm(slug));
    }

    @PostMapping("/{slug}/submit")
    public ApiResponse<FormDtos.PublicFormSubmissionResponse> submit(@PathVariable String slug, @Valid @RequestBody FormDtos.PublicFormSubmissionRequest request) {
        return ApiResponse.created(inquiryFormService.submitPublic(slug, request));
    }
}
