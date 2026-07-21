package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "cancelled_appointment_booking_doctors")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CancelledAppointmentBookingDoctors {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Appointments appointment;

    @ManyToOne
    Doctors doctor;

    @ManyToOne
    Patients patient;

    String reason;

    @CreationTimestamp
    Timestamp cancelledAt;

    @ManyToOne
    CompanyUsers cancelledBy;
}
