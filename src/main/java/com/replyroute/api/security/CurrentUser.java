package com.replyroute.api.security;

import com.replyroute.api.entity.AppUser;
import com.replyroute.api.enums.UserRole;

import java.util.UUID;

public record CurrentUser(
        UUID id,
        UUID companyId,
        UUID departmentId,
        String email,
        String fullName,
        UserRole role
) {
    public static CurrentUser from(AppUser user) {
        return new CurrentUser(
                user.getId(),
                user.getCompanyId(),
                user.getDepartmentId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole()
        );
    }

    public boolean isSuperAdmin() {
        return role == UserRole.SUPER_ADMIN;
    }

    public boolean isDepartmentUser() {
        return role == UserRole.DEPARTMENT_HEAD || role == UserRole.SOCIAL_MEDIA_HANDLER;
    }
}
