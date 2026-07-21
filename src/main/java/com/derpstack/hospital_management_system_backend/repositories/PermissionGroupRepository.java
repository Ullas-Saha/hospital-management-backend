package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.PermissionGroups;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.Optional;

public interface PermissionGroupRepository extends JpaRepository<PermissionGroups, Integer>, JpaSpecificationExecutor<PermissionGroups> {
    Optional<PermissionGroups> findByIdAndCompany(Integer id, Companies company);
    Page<PermissionGroups> findAllByCompany(Companies company, Pageable pageable);
}
