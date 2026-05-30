package com.replyroute.api.service;

import com.replyroute.api.entity.Inquiry;
import com.replyroute.api.enums.UserRole;
import com.replyroute.api.exception.ForbiddenException;
import com.replyroute.api.security.CurrentUser;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PermissionServiceTest {
    private final PermissionService service = new PermissionService();

    @Test
    void superAdminCanAccessAnyDepartment() {
        var user = new CurrentUser(UUID.randomUUID(), UUID.randomUUID(), null, "admin@replyroute.com", "Admin", UserRole.SUPER_ADMIN);

        assertThat(service.canAccessDepartment(user, UUID.randomUUID())).isTrue();
    }

    @Test
    void departmentUserCannotAccessOtherDepartmentInquiry() {
        var ownDepartment = UUID.randomUUID();
        var otherDepartment = UUID.randomUUID();
        var user = new CurrentUser(UUID.randomUUID(), UUID.randomUUID(), ownDepartment, "hr.user@yeti.com", "HR User", UserRole.SOCIAL_MEDIA_HANDLER);
        var inquiry = new Inquiry();
        inquiry.setAssignedDepartmentId(otherDepartment);

        assertThatThrownBy(() -> service.requireInquiryAccess(user, inquiry))
                .isInstanceOf(ForbiddenException.class);
    }
}
