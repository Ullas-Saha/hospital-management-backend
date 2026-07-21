package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface PatientsRepository extends JpaRepository<Patients, Integer>, JpaSpecificationExecutor<Patients> {
    Page<Patients> findPatientsByCompany(@NotNull Companies company, Pageable pageable);
    Optional<Patients> findByIdAndCompany(Integer id, Companies company);
    Page<Patients> findPatientsByCompanyAndPhone(@NotNull Companies company, @NotNull String phone, Pageable pageable);
    Boolean existsByCompanyAndPhoneAndMobileBelongsTo(Companies company,String phone, String mobileBelongsTo);
}
