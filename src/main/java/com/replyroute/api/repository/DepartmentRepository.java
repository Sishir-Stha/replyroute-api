package com.replyroute.api.repository;

import com.replyroute.api.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    List<Department> findByCompanyIdOrderByName(UUID companyId);
    List<Department> findByCompanyIdAndActiveTrueOrderByName(UUID companyId);
    Optional<Department> findByCompanyIdAndNameIgnoreCase(UUID companyId, String name);
}
