package com.replyroute.api.routing;

import com.replyroute.api.entity.Department;
import com.replyroute.api.entity.RoutingRule;
import com.replyroute.api.enums.Priority;
import com.replyroute.api.repository.DepartmentRepository;
import com.replyroute.api.repository.RoutingRuleRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoutingEngineServiceTest {
    private final RoutingRuleRepository routingRuleRepository = mock(RoutingRuleRepository.class);
    private final DepartmentRepository departmentRepository = mock(DepartmentRepository.class);
    private final RoutingEngineService service = new RoutingEngineService(routingRuleRepository, departmentRepository);

    @Test
    void routesVacancyMessageToHr() {
        var companyId = UUID.randomUUID();
        var hrId = UUID.randomUUID();
        var adminId = UUID.randomUUID();
        var hr = department(hrId, companyId, "HR");
        var admin = department(adminId, companyId, "Admin");
        var rule = rule(companyId, hrId, "Vacancy Inquiry Rule", "vacancy\nCV\ncareer", Priority.MEDIUM, 1);

        when(routingRuleRepository.findByCompanyIdAndActiveTrueOrderBySortOrderAsc(companyId)).thenReturn(List.of(rule));
        when(departmentRepository.findById(hrId)).thenReturn(Optional.of(hr));
        when(departmentRepository.findByCompanyIdAndNameIgnoreCase(companyId, "Admin")).thenReturn(Optional.of(admin));

        var decision = service.route(companyId, "Do you have vacancy? I want to send my CV.", "Career", "EMAIL");

        assertThat(decision.routedDepartment()).isEqualTo("HR");
        assertThat(decision.matchedKeywords()).contains("vacancy", "CV");
        assertThat(decision.confidence()).isGreaterThan(80);
    }

    @Test
    void routesNoMatchToAdmin() {
        var companyId = UUID.randomUUID();
        var adminId = UUID.randomUUID();
        var admin = department(adminId, companyId, "Admin");

        when(routingRuleRepository.findByCompanyIdAndActiveTrueOrderBySortOrderAsc(companyId)).thenReturn(List.of());
        when(departmentRepository.findByCompanyIdAndNameIgnoreCase(companyId, "Admin")).thenReturn(Optional.of(admin));

        var decision = service.route(companyId, "Please connect me with the concerned team.", "General", "WEBSITE_FORM");

        assertThat(decision.routedDepartment()).isEqualTo("Admin");
        assertThat(decision.matchedRule()).isEqualTo("No Matching Rule");
    }

    private RoutingRule rule(UUID companyId, UUID departmentId, String name, String keywords, Priority priority, int sortOrder) {
        var rule = new RoutingRule();
        rule.setId(UUID.randomUUID());
        rule.setCompanyId(companyId);
        rule.setName(name);
        rule.setKeywords(keywords);
        rule.setTargetDepartmentId(departmentId);
        rule.setPriority(priority);
        rule.setActive(true);
        rule.setSortOrder(sortOrder);
        return rule;
    }

    private Department department(UUID id, UUID companyId, String name) {
        var department = new Department();
        department.setId(id);
        department.setCompanyId(companyId);
        department.setName(name);
        department.setActive(true);
        return department;
    }
}
