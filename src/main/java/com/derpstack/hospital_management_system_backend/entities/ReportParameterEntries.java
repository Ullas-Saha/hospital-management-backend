package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Entity
@Table(name = "report_parameter_entries")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportParameterEntries {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "record", nullable = false)
    TestBookings record;

    @ManyToOne
    @JoinColumn(name = "parentTest")
    Tests parentTest;

    @ManyToOne
    Tests topMostParent;

    @ManyToOne
    @JoinColumn(name = "parent", nullable = false)
    Parameters parameter;

    @ManyToOne
    @JoinColumn(name = "enteredBy")
    CompanyUsers enteredBy;

    @Column
    String value;

    @ManyToOne
    ParameterRanges parameterRange;

    @ManyToOne
    TestChildren parameterChildLink;

    @Column(nullable = false)
    Boolean active;
    String impression;
    Boolean hide;
    String remarks;
    Boolean reEntry;
    String reCheckRemarks;
    Timestamp testDate;

    String lowerRange;
    String upperRange;
    String operateSign;
    String operateValue;
    String unitName;

    String testMethod;
    String lowerAlertRange;
    String upperAlertRange;
    String multipleRange;

    Boolean formatBasedReport;

    @Setter
    @Column(columnDefinition = "TEXT")
    String formatValue;
}