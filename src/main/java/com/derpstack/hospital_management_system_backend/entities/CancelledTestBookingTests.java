package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.dto.DiscountTypeInfoDTO;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "cancelled_test_booking_tests")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CancelledTestBookingTests {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    TestBookings testBooking;

    @ManyToOne
    Tests test;

    Double testCharge;

    Double discount;

    String discountType;

    String reason;

    @CreationTimestamp
    Timestamp cancelledAt;

    @ManyToOne
    CompanyUsers cancelledBy;
}
