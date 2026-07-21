package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Masters;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MasterRepository extends JpaRepository<Masters, Integer> {
    Page<Masters> findMastersByCompanyUser_Company(Companies company, Pageable pageable);
    Optional<Masters> findMastersByCompanyUser_UserPass_Username(String username);
    Page<Masters> findMastersByCompanyUser_CompanyAndActive(Companies company, Boolean active, Pageable pageable);
}
