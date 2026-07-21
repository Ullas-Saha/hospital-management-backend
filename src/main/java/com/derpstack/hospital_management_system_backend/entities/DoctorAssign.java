package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "doctor_assign")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorAssign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "doctor", nullable = false)
    Doctors doctor;

    @Column(nullable = false)
    Boolean applicableOnReport;

    @Column(nullable = false)
    Boolean applicableOnSign;

    @Column(nullable = false)
    Boolean bedSideTest;

    @Column(nullable = false)
    Boolean nonBedSideTest;

    @Column(nullable = false)
    Boolean applicationOnStamp;

    @Column
    String doctorSpeciality;

    @ManyToOne
    @JoinColumn(name = "dept")
    Departments dept;
}