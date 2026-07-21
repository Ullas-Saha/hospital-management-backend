package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.IPDPayments;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IPDPaymentsRepository extends JpaRepository<IPDPayments,Integer> {
    List<IPDPayments> findByIpdAdmission(IPDAdmission ipdAdmissionId);
}
