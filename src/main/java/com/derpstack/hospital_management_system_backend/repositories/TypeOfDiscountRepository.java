package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TypeOfDiscount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TypeOfDiscountRepository extends JpaRepository<TypeOfDiscount, Integer> {
    Page<TypeOfDiscount> findTypeOfDiscountByCompany(Companies company, Pageable pageable);
}
