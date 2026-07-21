package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Initials;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InitialsRepository extends JpaRepository<Initials, Integer> {
    List<Initials> findByCompanyAndGender(Companies company, String gender, Pageable pageable);
    Page<Initials> findByCompany(Companies company, Pageable pageable);
}
