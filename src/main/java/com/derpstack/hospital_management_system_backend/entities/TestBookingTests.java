package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Entity
@Table(name = "test_bookings_tests")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingTests {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne
    @JoinColumn(name = "test_booking", nullable = false)
    TestBookings testBooking;

    @ManyToOne
    @JoinColumn(name = "test", nullable = false)
    Tests test;

    @Column(name = "rate")
    Double rate;

    @Column(name = "disc_percentage")
    Double discPercentage;

    @Column(name = "disc_amount")
    Double discAmount;

    @Column(name = "payable")
    Double payable;

    @Column(name = "associate_charge")
    Double associateCharge;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    Timestamp createdAt = new Timestamp(System.currentTimeMillis());

    @Column(name = "updated_at")
    @Builder.Default
    Timestamp updatedAt = new Timestamp(System.currentTimeMillis());

    @ManyToOne
    TestPackage testPackage;
}