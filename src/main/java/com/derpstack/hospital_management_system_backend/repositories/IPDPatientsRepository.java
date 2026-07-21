package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.IPDPatients;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IPDPatientsRepository extends JpaRepository<IPDPatients,Integer> {

}
