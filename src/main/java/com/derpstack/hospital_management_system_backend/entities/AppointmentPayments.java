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
public class AppointmentPayments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Appointments appointment;

    String paymentMode;

    Double amount;

    @ManyToOne
    CompanyUsers collectedBy;

    @CreationTimestamp
    Timestamp createdAt;

    @Enumerated(EnumType.STRING)
    PaymentType paymentType;
}
