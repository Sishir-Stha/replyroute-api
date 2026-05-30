package com.replyroute.api.service;

import com.replyroute.api.entity.Inquiry;
import com.replyroute.api.enums.UserRole;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.security.CurrentUser;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PermissionService {
    public boolean canAccessDepartment(CurrentUser user, UUID departmentId) {
        if (user.isSuperAdmin()) {
            return true;
        }
        return user.departmentId() != null && user.departmentId().equals(departmentId);
    }

    public void requireDepartmentAccess(CurrentUser user, UUID departmentId) {
        if (!canAccessDepartment(user, departmentId)) {
            throw new ForbiddenException("You do not have access to this department");
        }
    }

    public void requireInquiryAccess(CurrentUser user, Inquiry inquiry) {
        requireDepartmentAccess(user, inquiry.getAssignedDepartmentId());
    }

    public void requireSuperAdmin(CurrentUser user) {
        if (!user.isSuperAdmin()) {
            throw new ForbiddenException("Super admin access required");
        }
    }

    public void requireCanAssignOwner(CurrentUser user, Inquiry inquiry) {
        if (user.role() == UserRole.SOCIAL_MEDIA_HANDLER) {
            throw new ForbiddenException("Social media handlers cannot assign owners");
        }
        requireInquiryAccess(user, inquiry);
    }

    public void requireCanUseForms(CurrentUser user, UUID departmentId) {
        if (user.role() == UserRole.SOCIAL_MEDIA_HANDLER) {
            throw new ForbiddenException("Social media handlers cannot access inquiry forms");
        }
        requireDepartmentAccess(user, departmentId);
    }

    public void requireFullAnalytics(CurrentUser user) {
        if (user.role() == UserRole.SOCIAL_MEDIA_HANDLER) {
            throw new ForbiddenException("Social media handlers cannot access full analytics");
        }
    }
}
