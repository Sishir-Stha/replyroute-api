package com.replyroute.api.integration.provider;

import com.replyroute.api.enums.Channel;
import com.replyroute.api.enums.IntegrationProvider;
import com.replyroute.api.integration.dto.InboundMessageDto;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class MetaWebhookProcessor implements WebhookProcessor {
    @Override
    public InboundMessageDto normalize(UUID companyId, Map<String, Object> payload) {
        var text = extractText(payload);
        var provider = payload.toString().toLowerCase().contains("instagram")
                ? IntegrationProvider.INSTAGRAM
                : IntegrationProvider.FACEBOOK;
        var channel = provider == IntegrationProvider.INSTAGRAM ? Channel.INSTAGRAM : Channel.FACEBOOK;
        return new InboundMessageDto(
                companyId,
                provider,
                channel,
                stringValue(payload.get("accountId")),
                stringValue(payload.getOrDefault("conversationId", payload.get("threadId"))),
                stringValue(payload.getOrDefault("messageId", UUID.randomUUID().toString())),
                stringValue(payload.get("senderId")),
                stringValue(payload.getOrDefault("senderName", "Social Sender")),
                null,
                null,
                text,
                payload.toString(),
                Instant.now()
        );
    }

    private String extractText(Map<String, Object> payload) {
        var direct = payload.get("messageText");
        if (direct == null) direct = payload.get("text");
        if (direct == null) direct = payload.get("message");
        return direct == null ? "" : direct.toString();
    }

    private String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
