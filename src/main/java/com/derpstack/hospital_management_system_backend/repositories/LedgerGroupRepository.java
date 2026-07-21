package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerGroupRepository extends JpaRepository<LedgerGroup, Integer> {
    Page<LedgerGroup> findAllByCompany(Companies company, Pageable pageable);
}
