package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Discounts;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountsRepository extends JpaRepository<Discounts, Integer> {
    Page<Discounts> findDiscountsByCompany(Companies company, Pageable pageable);
    Page<Discounts> findDiscountsByCompanyAndActive(Companies company, Boolean active, Pageable pageable);
}
