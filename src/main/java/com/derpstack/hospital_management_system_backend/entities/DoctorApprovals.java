package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "doctor_approvals")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorApprovals {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "doctor", nullable = false)
    Doctors doctor;

    @ManyToOne
    @JoinColumn(name = "department")
    Departments department;

    @ManyToOne
    @JoinColumn(name = "test_booking", nullable = false)
    TestBookings testBooking;
}