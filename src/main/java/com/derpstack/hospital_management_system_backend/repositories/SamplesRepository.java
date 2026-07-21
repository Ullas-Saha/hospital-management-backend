package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Machines;
import com.derpstack.hospital_management_system_backend.entities.Samples;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SamplesRepository extends JpaRepository<Samples, Integer> {
    Page<Samples> findByCompany(Companies company, Pageable pageable);
    Page<Samples> findByCompanyAndActive(Companies company, Boolean active, Pageable pageable);
}
