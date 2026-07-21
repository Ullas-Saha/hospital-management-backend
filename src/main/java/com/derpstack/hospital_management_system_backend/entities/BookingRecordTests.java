package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Entity
@Table(name = "booking_record_tests")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BookingRecordTests {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    TestBookings record;

    @ManyToOne
    Tests test;

    @Setter
    Boolean sampleCollected;

    @Setter
    Boolean receivedByLab;

    @Setter
    Boolean worksheetGenerated;

    @Setter
    Boolean entryDone;

    @Setter
    Boolean verified;

    @Setter
    Boolean approved;

    @ManyToOne
    @Setter
    CompanyUsers verifiedBy;

    @Setter
    @Column(name = "sample_collected_at")
    Timestamp sampleCollectedAt;

    @Setter
    @Column(name = "received_by_lab_at")
    Timestamp receivedByLabAt;

    @Setter
    @Column(name = "worksheet_generated_at")
    Timestamp worksheetGeneratedAt;

    @Setter
    @Column(name = "entry_done_at")
    Timestamp entryDoneAt;

    @Setter
    @Column(name = "approved_at")
    Timestamp approvedAt;

    @Setter
    @Column(name = "verified_at")
    Timestamp verifiedAt;

}
