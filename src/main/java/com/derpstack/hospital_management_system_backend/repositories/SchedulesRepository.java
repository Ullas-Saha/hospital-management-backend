package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.Schedules;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SchedulesRepository extends JpaRepository<Schedules, Integer> {
    Optional<Schedules> findByDoctor(Doctors doctor);

    Optional<Schedules> findByDoctorIdAndCompany(Integer doctorId, Companies company);
    Boolean existsByDoctor(Doctors doctors);
}