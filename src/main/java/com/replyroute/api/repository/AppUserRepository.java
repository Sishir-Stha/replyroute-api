package com.replyroute.api.repository;

import com.replyroute.api.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    List<AppUser> findByCompanyIdOrderByFullName(UUID companyId);
    List<AppUser> findByCompanyIdAndDepartmentIdOrderByFullName(UUID companyId, UUID departmentId);
}
