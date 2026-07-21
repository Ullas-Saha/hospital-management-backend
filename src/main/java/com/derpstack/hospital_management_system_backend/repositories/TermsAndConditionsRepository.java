package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TermsAndConditions;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TermsAndConditionsRepository extends JpaRepository<TermsAndConditions, Integer> {

    Optional<TermsAndConditions> findById(Integer id);

    Optional<TermsAndConditions> findByCompany(Companies company);

    void deleteById(Integer id);
}
