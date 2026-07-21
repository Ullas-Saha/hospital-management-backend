package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "appointment_doctors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDoctors {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Appointments appointment;

    @ManyToOne
    Schedules schedule;
    Double rate;
    Double discPercentage;
    Double discAmount;
    Double payable;
    Double associateCharge;
}
