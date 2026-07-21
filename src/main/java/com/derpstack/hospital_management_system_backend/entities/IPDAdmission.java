package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "ipd_admission")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDAdmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Column(name = "admission_id_uni")
    String admissionId;

    @ManyToOne(fetch = FetchType.EAGER)
    Associates associates;

    @ManyToOne(fetch = FetchType.EAGER)
    Patients patients;

    String admittedByName;
    String admittedByPhone;

    @ManyToOne(fetch = FetchType.EAGER)
    Bed bed;

    @ManyToOne(fetch = FetchType.EAGER)
    Associates provider;

    @ManyToOne(fetch = FetchType.EAGER)
    Doctors doctorInChargeFirst;

    @ManyToOne(fetch = FetchType.EAGER)
    Doctors doctorInChargeSecond;

    String provisionalDiagnosis;

    String priority;

    Boolean vip;
    Boolean discharged;
    String referredFrom;
    String inHouseRemarks;
    String remarks;
    String foodHabits;

    Timestamp dischargeDateTime;

    @OneToMany(mappedBy = "admission", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    List<IPDAdmissionServiceMapping> ipdServices;

    @ManyToOne(fetch = FetchType.EAGER)
    Companies company;


    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}
