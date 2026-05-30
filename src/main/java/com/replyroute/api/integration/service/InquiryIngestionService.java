package com.replyroute.api.integration.service;

import com.replyroute.api.entity.ExternalMessageLog;
import com.replyroute.api.enums.MessageDirection;
import com.replyroute.api.integration.dto.InboundMessageDto;
import com.replyroute.api.repository.ExternalMessageLogRepository;
import com.replyroute.api.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InquiryIngestionService {
    private final ExternalMessageLogRepository externalMessageLogRepository;
    private final InquiryService inquiryService;

    @Transactional
    public void ingest(InboundMessageDto inbound) {
        if (inbound.externalMessageId() != null && externalMessageLogRepository
                .findByCompanyIdAndProviderAndExternalMessageId(inbound.companyId(), inbound.provider(), inbound.externalMessageId())
                .isPresent()) {
            return;
        }

        var log = new ExternalMessageLog();
        log.setCompanyId(inbound.companyId());
        log.setProvider(inbound.provider());
        log.setExternalAccountId(inbound.externalAccountId());
        log.setExternalConversationId(inbound.externalConversationId());
        log.setExternalMessageId(inbound.externalMessageId());
        log.setDirection(MessageDirection.INBOUND);
        log.setPayload(inbound.rawPayload() == null ? "{}" : inbound.rawPayload());

        try {
            if (inbound.messageText() != null && !inbound.messageText().isBlank()) {
                inquiryService.createRoutedInquiry(
                        inbound.companyId(),
                        inbound.senderName(),
                        inbound.senderEmail(),
                        inbound.senderPhone(),
                        null,
                        inbound.messageText(),
                        inbound.channel(),
                        "External Message",
                        inbound.provider().name(),
                        inbound.externalAccountId(),
                        inbound.externalConversationId(),
                        inbound.externalMessageId(),
                        inbound.externalSenderId(),
                        inbound.rawPayload()
                );
                log.setProcessed(true);
            }
        } catch (RuntimeException exception) {
            log.setProcessed(false);
            log.setProcessingError(exception.getMessage());
        }

        externalMessageLogRepository.save(log);
    }
}
