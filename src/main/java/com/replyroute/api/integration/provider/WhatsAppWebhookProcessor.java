package com.replyroute.api.integration.provider;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.integration.dto.InboundMessageDto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class WhatsAppWebhookProcessor implements WebhookProcessor {
    @Override
    public InboundMessageDto normalize(UUID companyId, Map<String, Object> payload) {
        return new InboundMessageDto(
                companyId,
                IntegrationProvider.WHATSAPP,
                Channel.WHATSAPP,
                stringValue(payload.get("accountId")),
                stringValue(payload.get("conversationId")),
                stringValue(payload.getOrDefault("messageId", UUID.randomUUID().toString())),
                stringValue(payload.get("senderId")),
                stringValue(payload.getOrDefault("senderName", "WhatsApp Sender")),
                null,
                stringValue(payload.get("senderPhone")),
                stringValue(payload.getOrDefault("messageText", payload.getOrDefault("text", ""))),
                payload.toString(),
                Instant.now()
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
