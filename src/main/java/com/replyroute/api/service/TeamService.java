package com.replyroute.api.service;

import com.replyroute.api.dto.TeamDtos;
import com.replyroute.api.entity.AppUser;
import com.replyroute.api.enums.UserRole;
import com.replyroute.api.exception.BadRequestException;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.AppUserRepository;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final AppUserRepository appUserRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionService permissionService;
    private final ApiMapper mapper;

    public List<TeamDtos.UserSummaryDto> list(CurrentUser user) {
        permissionService.requireSuperAdmin(user);
        return appUserRepository.findByCompanyIdOrderByFullName(user.companyId()).stream().map(mapper::toUserSummaryDto).toList();
    }

    @Transactional
    public TeamDtos.UserSummaryDto create(CurrentUser user, TeamDtos.UserRequest request) {
        permissionService.requireSuperAdmin(user);
        if (appUserRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }
        var appUser = new AppUser();
        appUser.setCompanyId(user.companyId());
        apply(appUser, request);
        appUser.setPasswordHash(passwordEncoder.encode(request.password() == null || request.password().isBlank() ? "demo123" : request.password()));
        return mapper.toUserSummaryDto(appUserRepository.save(appUser));
    }

    @Transactional
    public TeamDtos.UserSummaryDto update(CurrentUser user, UUID id, TeamDtos.UserRequest request) {
        permissionService.requireSuperAdmin(user);
        var appUser = getUser(user, id);
        apply(appUser, request);
        if (request.password() != null && !request.password().isBlank()) {
            appUser.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return mapper.toUserSummaryDto(appUserRepository.save(appUser));
    }

    @Transactional
    public TeamDtos.UserSummaryDto toggle(CurrentUser user, UUID id) {
        permissionService.requireSuperAdmin(user);
        var appUser = getUser(user, id);
        appUser.setActive(!appUser.isActive());
        return mapper.toUserSummaryDto(appUserRepository.save(appUser));
    }

    private AppUser getUser(CurrentUser user, UUID id) {
        return appUserRepository.findById(id)
                .filter(appUser -> appUser.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void apply(AppUser appUser, TeamDtos.UserRequest request) {
        appUser.setFullName(request.fullName().trim());
        appUser.setEmail(request.email().trim().toLowerCase());
        appUser.setRole(request.role());
        if (request.role() == UserRole.SUPER_ADMIN) {
            appUser.setDepartmentId(null);
        } else {
            var departmentId = request.departmentId();
            if (departmentId == null) {
                throw new BadRequestException("Department is required for department users");
            }
            departmentRepository.findById(departmentId).orElseThrow(() -> new NotFoundException("Department not found"));
            appUser.setDepartmentId(departmentId);
        }
        appUser.setActive(request.active() == null || request.active());
    }
}
