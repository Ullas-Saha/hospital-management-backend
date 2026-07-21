package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Phlebotomists;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhlebotomistsRepository extends JpaRepository<Phlebotomists, Integer> {
    Optional<Phlebotomists> findByCompanyUser(CompanyUsers user);
    Page<Phlebotomists> findByCompanyUser_Company(Companies user, Pageable pageable);
}
