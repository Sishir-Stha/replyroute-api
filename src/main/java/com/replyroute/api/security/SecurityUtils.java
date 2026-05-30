package com.replyroute.api.security;

import com.replyroute.api.exception.ForbiddenException;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static CurrentUser currentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CurrentUser currentUser)) {
            throw new ForbiddenException("Authentication required");
        }
        return currentUser;
    }
}
