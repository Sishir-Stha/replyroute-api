package com.replyroute.api.integration.controller;

import com.replyroute.api.dto.ApiResponse;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.integration.provider.EmailWebhookProcessor;
import com.replyroute.api.integration.provider.MetaWebhookProcessor;
import com.replyroute.api.integration.provider.WhatsAppWebhookProcessor;
import com.replyroute.api.integration.service.InquiryIngestionService;
import com.replyroute.api.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {
    private final CompanyRepository companyRepository;
    private final MetaWebhookProcessor metaWebhookProcessor;
    private final WhatsAppWebhookProcessor whatsAppWebhookProcessor;
    private final EmailWebhookProcessor emailWebhookProcessor;
    private final InquiryIngestionService inquiryIngestionService;

    @Value("${app.meta.verify-token}")
    private String metaVerifyToken;

    @GetMapping("/meta")
    public ResponseEntity<String> verifyMeta(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge
    ) {
        if ("subscribe".equals(mode) && metaVerifyToken.equals(token)) {
            return ResponseEntity.ok(challenge == null ? "" : challenge);
        }
        throw new ForbiddenException("Invalid webhook verify token");
    }

    @PostMapping("/meta")
    public ApiResponse<Void> meta(@RequestBody Map<String, Object> payload) {
        inquiryIngestionService.ingest(metaWebhookProcessor.normalize(companyId(), payload));
        return ApiResponse.ok(null);
    }

    @GetMapping("/whatsapp")
    public ResponseEntity<String> verifyWhatsApp(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge
    ) {
        if ("subscribe".equals(mode) && metaVerifyToken.equals(token)) {
            return ResponseEntity.ok(challenge == null ? "" : challenge);
        }
        throw new ForbiddenException("Invalid webhook verify token");
    }

    @PostMapping("/whatsapp")
    public ApiResponse<Void> whatsApp(@RequestBody Map<String, Object> payload) {
        inquiryIngestionService.ingest(whatsAppWebhookProcessor.normalize(companyId(), payload));
        return ApiResponse.ok(null);
    }

    @PostMapping("/email")
    public ApiResponse<Void> email(@RequestBody Map<String, Object> payload) {
        inquiryIngestionService.ingest(emailWebhookProcessor.normalize(companyId(), payload));
        return ApiResponse.ok(null);
    }

    private java.util.UUID companyId() {
        return companyRepository.findBySlug("yeti-airlines-demo")
                .or(() -> companyRepository.findFirstByActiveTrueOrderByCreatedAtAsc())
                .orElseThrow()
                .getId();
    }
}
