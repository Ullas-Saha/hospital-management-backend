package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;


public interface AssociatesRepository extends JpaRepository<Associates, Integer>, JpaSpecificationExecutor<Associates> {
    Page<Associates> findByCompanyAndActive(Companies company, Boolean active, Pageable pageable);
    Page<Associates> findByCompany(Companies company, Pageable pageable);
}
