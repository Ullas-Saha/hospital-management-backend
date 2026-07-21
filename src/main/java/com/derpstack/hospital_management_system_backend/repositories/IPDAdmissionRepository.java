package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface IPDAdmissionRepository extends JpaRepository<IPDAdmission,Integer>, JpaSpecificationExecutor<IPDAdmission> {
    List<IPDAdmission> findAllByCompany(Companies company);
    boolean existsByPatientsAndDischargedTrue(Patients patients);
    boolean existsByPatients(Patients patients);
}
