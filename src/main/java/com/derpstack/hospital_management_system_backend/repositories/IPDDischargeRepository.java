package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.IPDDischarge;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IPDDischargeRepository extends JpaRepository<IPDDischarge,Integer> {

    Optional<IPDDischarge> findByIpdAdmission_Id(@NonNull  Integer ipdAdmissionId);
}
