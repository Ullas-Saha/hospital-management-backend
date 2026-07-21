package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorsRepository extends JpaRepository<Doctors, Integer> {
    Page<Doctors> findDoctorsByCompanyUser_Company(Companies companyUserCompany, Pageable pageable);
    Page<Doctors> findDoctorsByCompanyUser_CompanyAndActive(Companies companyUserCompany, Boolean active, Pageable pageable);
    Optional<Doctors> findDoctorsByCompanyUser_UserPass_Username(String username);
}
