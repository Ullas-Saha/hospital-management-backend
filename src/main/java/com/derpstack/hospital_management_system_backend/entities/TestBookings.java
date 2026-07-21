package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "test_bookings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestBookings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    String bookingId;
    String billId;

    @ManyToOne
    @JoinColumn(name = "booked_by")
    CompanyUsers bookedBy;

    @NotNull
    @ManyToOne
    Associates associate;

    @NotNull
    @ManyToOne
    Companies company;

    @NotNull
    @ManyToOne
    Patients patient;

    @NotNull
    @Column(name = "org_provided_service")
    Boolean orgProvidedService;

    String referredFrom;

    @ManyToOne
    @JoinColumn(name = "referred_by_primary")
    Doctors referredByPrimary;

    @ManyToOne
    @JoinColumn(name = "referred_by_secondary")
    Doctors referredBySecondary;

    @ManyToOne
    @JoinColumn(name = "collector")
    Associates collector;

    String inHouseRemarks;
    String remarks;

    @Column(name = "phlebotomist_charge")
    Double phlebotomistCharge;

    Double rate;

    @Column(name = "disc_percentage")
    Double discPercentage;

    Double payable;

    @Column(name = "booked_for")
    Timestamp bookedFor;

    String priority;

    @ManyToOne
    @JoinColumn(name = "service_performed_by")
    CompanyUsers servicePerformedBy;

    @Column(name = "inform_report_verbally")
    Boolean informReportVerbally;

    @Column(name = "house_collection")
    Boolean houseCollection;

    @Column(name = "outside_collection")
    Boolean outsideCollection;

    @Column(name = "report_deliver_at")
    String reportDeliverAt;

    @Setter
    @Column(name = "received_amount")
    Double receivedAmount;

    @ManyToOne
    @JoinColumn(name = "collector_phlebo")
    Phlebotomists collectorPhlebo;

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
    @Column(name = "gross_total", nullable = false)
    Double grossTotal;

    @ManyToOne
    @JoinColumn(name = "discount_type_id")
    TypeOfDiscount discountType;

    @Setter
    @Column(name = "net_total", nullable = false)
    Double netTotal;

    @Setter
    Double refundAmount;

    Double refundedAmount;

    @ManyToOne
    @Setter
    CompanyUsers refundedBy;

    @Setter
    Timestamp refundedAt;

    @Setter
    Boolean refunded;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    Timestamp createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Timestamp updatedAt;
}