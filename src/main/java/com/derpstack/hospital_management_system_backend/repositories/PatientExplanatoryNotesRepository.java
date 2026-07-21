package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.PatientExplanatoryNotes;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PatientExplanatoryNotesRepository extends JpaRepository<PatientExplanatoryNotes, Integer> {
    List<PatientExplanatoryNotes> findAllByTest(Tests test);
    Optional<PatientExplanatoryNotes> findById(int id);
}
