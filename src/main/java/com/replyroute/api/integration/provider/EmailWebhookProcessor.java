package com.replyroute.api.integration.provider;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.integration.dto.InboundMessageDto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class EmailWebhookProcessor implements WebhookProcessor {
    @Override
    public InboundMessageDto normalize(UUID companyId, Map<String, Object> payload) {
        return new InboundMessageDto(
                companyId,
                IntegrationProvider.EMAIL,
                Channel.EMAIL,
                stringValue(payload.get("accountId")),
                stringValue(payload.get("threadId")),
                stringValue(payload.getOrDefault("messageId", UUID.randomUUID().toString())),
                stringValue(payload.get("from")),
                stringValue(payload.getOrDefault("senderName", payload.get("from"))),
                stringValue(payload.get("senderEmail")),
                null,
                stringValue(payload.getOrDefault("messageText", payload.getOrDefault("body", ""))),
                payload.toString(),
                Instant.now()
        );
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
