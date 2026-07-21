package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.DoctorAssign;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoctorAssignRepository extends JpaRepository<DoctorAssign, Integer> {
    Page<DoctorAssign> findByDoctor_CompanyUser_Company(Companies doctorCompanyUserCompany, Pageable pageable);
    List<DoctorAssign> findByDoctor(Doctors doctors);
}