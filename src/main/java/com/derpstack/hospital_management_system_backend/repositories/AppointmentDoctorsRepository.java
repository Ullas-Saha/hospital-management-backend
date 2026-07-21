package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.AppointmentDoctors;
import com.derpstack.hospital_management_system_backend.entities.Appointments;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentDoctorsRepository extends JpaRepository<AppointmentDoctors, Integer> {
    Page<AppointmentDoctors> findByAppointment(Appointments appointments, Pageable pageable);
    List<AppointmentDoctors> findByAppointment(Appointments appointments);
}
