package com.replyroute.api.integration.provider;

import com.replyroute.api.integration.dto.InboundMessageDto;

import java.util.Map;
import java.util.UUID;

public interface WebhookProcessor {
    InboundMessageDto normalize(UUID companyId, Map<String, Object> payload);
}
