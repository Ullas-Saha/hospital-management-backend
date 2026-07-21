package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IPDServiceCategoryRepository extends JpaRepository<IPDServiceCategory, Integer> {
    List<IPDServiceCategory> findAllByCompany(Companies company);
}
