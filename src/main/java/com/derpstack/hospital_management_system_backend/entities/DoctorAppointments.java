package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doctor_appointments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorAppointments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Appointments appointment;

    @ManyToOne
    AppointmentDoctors doctor;
}
