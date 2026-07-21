package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Appointments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Setter
    String billId;

    @Setter
    String bookingId;

    @ManyToOne
    @JoinColumn(name = "patient", referencedColumnName = "id", nullable = false)
    Patients patient;

    Timestamp appointmentTime;

    @Setter
    @Column(name = "received_amount")
    Double receivedAmount;

    @Setter
    @Column(name = "total_amount", nullable = false)
    Double totalAmount;

    @Column(name = "discount", nullable = false)
    Double discount;

    @Setter
    @Column(name = "due_amount", nullable = false)
    Double dueAmount;

    @Setter
    @Column(name = "bill_total", nullable = false)
    Double billTotal;

    @Setter
    @Column(name = "test_discount_amount", nullable = false)
    Double testDiscountAmount;

    @Setter
    @Column(name = "net_total", nullable = false)
    Double netTotal;

    @Setter
    Double refundAmount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Timestamp updatedAt;

    @Setter
    @OneToMany
    List<AppointmentDoctors> doctors;

    @Setter
    @OneToMany
    List<AppointmentPayments> payments;

    @ManyToOne
    CompanyUsers refundedBy;
    Timestamp refundedAt;
    Double refundedAmount;
    String refundMode;
    Boolean refunded;

    public static Appointments fromAppointment(Patients patient, Timestamp appointmentTime, Double receivedAmount, Double totalAmount, Double discount, Double dueAmount, Double billTotal, Double DiscountAmount, Double netTotal, Double refundAmount) {
        return Appointments.builder()
                .patient(patient)
                .appointmentTime(appointmentTime)
                .receivedAmount(receivedAmount)
                .totalAmount(totalAmount)
                .discount(discount)
                .dueAmount(dueAmount)
                .billTotal(billTotal)
                .testDiscountAmount(DiscountAmount)
                .netTotal(netTotal)
                .refundAmount(refundAmount)
                .doctors(new ArrayList<>())
                .payments(new ArrayList<>())
                .refundedBy(null)
                .refundedAt(null)
                .refunded(false)
                .build();
    }
}
