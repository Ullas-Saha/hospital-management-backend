package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmissionServiceMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IPDAdmissionServiceMappingRepository extends JpaRepository<IPDAdmissionServiceMapping, Integer> {
    List<IPDAdmissionServiceMapping> findIPDAdmissionServiceMappingByAdmission(IPDAdmission admission);
}
