package com.replyroute.api.dto;

import java.util.List;

public record ApiErrorResponse(
        int status,
        String message,
        List<String> errors
) {
}
