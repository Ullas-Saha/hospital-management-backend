package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.MarketExec;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MarketExecRepository extends JpaRepository<MarketExec, Integer>, JpaSpecificationExecutor<MarketExec> {
    Page<MarketExec> findByCompany(Companies company, Pageable pageable);
}
