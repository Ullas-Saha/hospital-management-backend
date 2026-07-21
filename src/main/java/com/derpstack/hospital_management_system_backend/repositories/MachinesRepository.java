package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Machines;
import com.derpstack.hospital_management_system_backend.entities.Signatures;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MachinesRepository extends JpaRepository<Machines, Integer> {
    Page<Machines> findByCompany(Companies company, Pageable pageable);
    Page<Machines> findByCompanyAndActive(Companies company, Boolean active, Pageable pageable);
}
