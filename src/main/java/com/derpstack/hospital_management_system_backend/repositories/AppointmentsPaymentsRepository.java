package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.AppointmentPayments;
import com.derpstack.hospital_management_system_backend.entities.Appointments;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentsPaymentsRepository extends JpaRepository<AppointmentPayments, Integer> {
    List<AppointmentPayments> findByAppointment(Appointments appointments);
}
