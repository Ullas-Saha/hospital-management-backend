package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "referral_report")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReferralReport {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    Integer id;

    @Column(unique = true, nullable = false)
    String reportId;

    @ManyToOne
    TestBookings booking;

    @ManyToOne
    Referrals referral;

    @CreationTimestamp
    Timestamp createdAt;
}
