package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Ledger;
import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LedgerRepository extends JpaRepository<Ledger, Integer>, JpaSpecificationExecutor<Ledger> {
    Page<Ledger> findAllByCompany(Companies company, Pageable pageable);
}
