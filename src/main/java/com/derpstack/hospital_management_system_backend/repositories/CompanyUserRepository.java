package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;


public interface CompanyUserRepository extends JpaRepository<CompanyUsers, Integer>, JpaSpecificationExecutor<CompanyUsers> {

    Page<CompanyUsers> findCompanyUsersByCompany(Companies company, Pageable pageable);
    Page<CompanyUsers> findCompanyUsersByCompanyAndActive(Companies company, Boolean active, Pageable pageable);
    Optional<CompanyUsers> findCompanyUsersByUserPass_Username(String username);
    Boolean existsByUserPass_Username(String username);

    Optional<CompanyUsers> findByUserPass(UserPass userPass);
}
