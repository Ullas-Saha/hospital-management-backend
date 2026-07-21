
package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "ipd_admission_service_mapping")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDAdmissionServiceMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    IPDService ipdService;

    @ManyToOne
    Tests diagnosticService;

    @ManyToOne
    IPDAdmission admission;

    Double rate;

    Double discPercentage;

    Double discAmount;

    Double payable;

    Double qyt;

    String dateOfBooking;

    @ManyToOne
    CompanyUsers bookedBy;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}
