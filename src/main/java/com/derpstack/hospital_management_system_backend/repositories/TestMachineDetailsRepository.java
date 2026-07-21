package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestMachineDetails;
import com.derpstack.hospital_management_system_backend.entities.TestPatientInstructions;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestMachineDetailsRepository extends JpaRepository<TestMachineDetails, Integer> {
    List<TestMachineDetails> findByTest(Tests test);
    Optional<TestMachineDetails> findById(int id);
}
