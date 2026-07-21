package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "report_entries")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportEntries {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    TestBookings record;

    @ManyToOne
    TestRanges testRange;

    @ManyToOne
    @Setter
    CompanyUsers enteredBy;

    @Setter
    @Column(columnDefinition = "TEXT")
    String value;

    @Setter
    Boolean active;

    @ManyToOne
    Tests test;

    @ManyToOne
    TestChildren parentChildLink;

    @ManyToOne
    Tests topMostParent;

    @Setter
    String impression;

    @Setter
    Boolean hide;

    @Setter
    String remarks;

    @Setter
    Boolean reEntry;

    @Setter
    String reCheckRemarks;

    @Setter
    Timestamp testDate;

    @Setter
    String lowerRange;
    @Setter
    String upperRange;
    @Setter
    String operateSign;
    @Setter
    String operateValue;
    @Setter
    String unitName;
    @Setter
    String testMethod;
    @Setter
    String lowerAlertRange;
    @Setter
    String upperAlertRange;
    @Setter
    String multipleRange;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;

    @Setter
    Boolean formatBasedReport;

    @Setter
    @Column(columnDefinition = "TEXT")
    String formatValue;

    @Setter
    Boolean draft;
}
