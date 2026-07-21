package com.derpstack.hospital_management_system_backend.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "ipd_patients")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDPatients {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @OneToOne
    @JoinColumn(name = "patient_id")
    Patients patient;

    String maritalStatus;
    String height;
    String weight;
    String bloodGroup;
    String nationality;
    String race;
    String religion;
    String education;
    String occupation;
    String aadhaarNo;
    String panNo;
    String voterNo;
    String presentAddress;
    String presentPO;
    String presentPS;
    String presentPINCode;
    String parmanentAddress;
    String parmanentPO;
    String parmanentPS;
    String parmanentPINCode;

    String kinName1;
    String kinRelation1;
    String kinPhone1;
    String kinAddress1;

    String kinName2;
    String kinRelation2;
    String kinPhone2;
    String kinAddress2;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;

}
