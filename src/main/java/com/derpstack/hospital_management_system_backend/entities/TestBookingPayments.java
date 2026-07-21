package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "test_booking_payments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestBookingPayments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    TestBookings testBooking;

    String paymentMode;

    Double amount;

    @ManyToOne
    CompanyUsers collectedBy;

    @CreationTimestamp
    Timestamp createdAt;

    @Enumerated(EnumType.STRING)
    PaymentType paymentType;
}
