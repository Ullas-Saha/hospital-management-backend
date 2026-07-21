package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.CompanyAdmins;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyAdminRepository extends JpaRepository<CompanyAdmins, Integer> {
    Optional<CompanyAdmins> findCompanyAdminsByUserPass_Username(String username);
    Boolean existsByUserPass_Username(String username);
}
