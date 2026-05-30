package com.replyroute.api.integration.dto;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.IntegrationProvider;

import java.time.Instant;
import java.util.UUID;

public record InboundMessageDto(
        UUID companyId,
        IntegrationProvider provider,
        Channel channel,
        String externalAccountId,
        String externalConversationId,
        String externalMessageId,
        String externalSenderId,
        String senderName,
        String senderEmail,
        String senderPhone,
        String messageText,
        String rawPayload,
        Instant receivedAt
) {
}
