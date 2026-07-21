package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Appointments;
import com.derpstack.hospital_management_system_backend.entities.CancelledAppointmentBookingDoctors;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CancelledAppointmentBookingDoctorsRepository extends JpaRepository<CancelledAppointmentBookingDoctors, Integer> {
    List<CancelledAppointmentBookingDoctors> findByAppointment(Appointments appointment);
}
