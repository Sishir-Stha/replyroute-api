package com.replyroute.api.service;

import com.replyroute.api.dto.RoutingDtos;
import com.replyroute.api.entity.RoutingRule;
import com.replyroute.api.exception.NotFoundException;
import com.replyroute.api.mapper.ApiMapper;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.RoutingRuleRepository;
import com.replyroute.api.security.CurrentUser;
import com.replyroute.api.util.StringListCodec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoutingRuleService {
    private final RoutingRuleRepository routingRuleRepository;
    private final DepartmentRepository departmentRepository;
    private final PermissionService permissionService;
    private final ApiMapper mapper;

    public List<RoutingDtos.RoutingRuleDto> list(CurrentUser user) {
        permissionService.requireSuperAdmin(user);
        return routingRuleRepository.findByCompanyIdOrderBySortOrderAsc(user.companyId()).stream()
                .map(mapper::toRoutingRuleDto)
                .toList();
    }

    @Transactional
    public RoutingDtos.RoutingRuleDto create(CurrentUser user, RoutingDtos.RoutingRuleRequest request) {
        permissionService.requireSuperAdmin(user);
        requireDepartment(user.companyId(), request.targetDepartmentId());
        var rule = new RoutingRule();
        rule.setCompanyId(user.companyId());
        apply(rule, request);
        return mapper.toRoutingRuleDto(routingRuleRepository.save(rule));
    }

    @Transactional
    public RoutingDtos.RoutingRuleDto update(CurrentUser user, UUID id, RoutingDtos.RoutingRuleRequest request) {
        permissionService.requireSuperAdmin(user);
        var rule = getRule(user, id);
        requireDepartment(user.companyId(), request.targetDepartmentId());
        apply(rule, request);
        return mapper.toRoutingRuleDto(routingRuleRepository.save(rule));
    }

    @Transactional
    public RoutingDtos.RoutingRuleDto toggle(CurrentUser user, UUID id) {
        permissionService.requireSuperAdmin(user);
        var rule = getRule(user, id);
        rule.setActive(!rule.isActive());
        return mapper.toRoutingRuleDto(routingRuleRepository.save(rule));
    }

    @Transactional
    public void delete(CurrentUser user, UUID id) {
        permissionService.requireSuperAdmin(user);
        routingRuleRepository.delete(getRule(user, id));
    }

    private RoutingRule getRule(CurrentUser user, UUID id) {
        return routingRuleRepository.findById(id)
                .filter(rule -> rule.getCompanyId().equals(user.companyId()))
                .orElseThrow(() -> new NotFoundException("Routing rule not found"));
    }

    private void apply(RoutingRule rule, RoutingDtos.RoutingRuleRequest request) {
        rule.setName(request.name().trim());
        rule.setDescription(request.description());
        rule.setKeywords(StringListCodec.encode(request.keywords()));
        rule.setTargetDepartmentId(request.targetDepartmentId());
        rule.setPriority(request.priority());
        rule.setActive(request.active() == null || request.active());
        rule.setSortOrder(request.sortOrder() == null ? rule.getSortOrder() : request.sortOrder());
        rule.setRoutingReason(request.routingReason());
        rule.setNextAction(request.nextAction());
    }

    private void requireDepartment(UUID companyId, UUID departmentId) {
        departmentRepository.findById(departmentId)
                .filter(department -> department.getCompanyId().equals(companyId))
                .orElseThrow(() -> new NotFoundException("Target department not found"));
    }
}
