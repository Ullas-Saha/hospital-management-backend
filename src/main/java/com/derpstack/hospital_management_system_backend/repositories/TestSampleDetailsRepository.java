package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.PatientExplanatoryNotes;
import com.derpstack.hospital_management_system_backend.entities.TestSampleDetails;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TestSampleDetailsRepository extends JpaRepository<TestSampleDetails, Integer> {
    List<TestSampleDetails> findByTest(Tests test);
    Optional<TestSampleDetails> findById(int id);
}
