package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.IPDBilling;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface IPDBillingRepository extends JpaRepository<IPDBilling, Integer>, JpaSpecificationExecutor<IPDBilling> {
    Optional<IPDBilling> findByIpdAdmission_Id(Integer ipdAdmissionId);
}
