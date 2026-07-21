package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Companies, Integer> {
    Optional<Companies> findByCode(String name);
    Boolean existsByCode(String code);
    void deleteByCode(String code);
}
