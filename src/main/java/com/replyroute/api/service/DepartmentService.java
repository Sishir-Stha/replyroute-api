package com.replyroute.api.service;

import com.replyroute.api.dto.DepartmentDtos;
import com.replyroute.api.entity.Department;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final PermissionService permissionService;
    private final ApiMapper mapper;

    public List<DepartmentDtos.DepartmentDto> list(CurrentUser user) {
        permissionService.requireSuperAdmin(user);
        return departmentRepository.findByCompanyIdOrderByName(user.companyId()).stream().map(mapper::toDepartmentDto).toList();
    }

    @Transactional
    public DepartmentDtos.DepartmentDto create(CurrentUser user, DepartmentDtos.DepartmentRequest request) {
        permissionService.requireSuperAdmin(user);
        var department = new Department();
        department.setCompanyId(user.companyId());
        apply(department, request);
        return mapper.toDepartmentDto(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentDtos.DepartmentDto update(CurrentUser user, UUID id, DepartmentDtos.DepartmentRequest request) {
        permissionService.requireSuperAdmin(user);
        var department = getDepartment(user, id);
        apply(department, request);
        return mapper.toDepartmentDto(departmentRepository.save(department));
    }

    @Transactional
    public DepartmentDtos.DepartmentDto toggle(CurrentUser user, UUID id) {
        permissionService.requireSuperAdmin(user);
        var department = getDepartment(user, id);
        department.setActive(!department.isActive());
        return mapper.toDepartmentDto(departmentRepository.save(department));
    }

    private Department getDepartment(CurrentUser user, UUID id) {
        return departmentRepository.findById(id)
                .filter(department -> department.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("Department not found"));
    }

    private void apply(Department department, DepartmentDtos.DepartmentRequest request) {
        department.setName(request.name().trim());
        department.setDescription(request.description());
        department.setSlaMinutes(request.slaMinutes() <= 0 ? 240 : request.slaMinutes());
        department.setActive(request.active() == null || request.active());
    }
}
