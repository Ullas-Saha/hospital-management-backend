package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "patients")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Patients {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Setter
    String regId;

    @NotNull
    @ManyToOne
    Companies company;

    @Setter
    @Column(unique = true)
    String code;

    @NotNull
    String name;

    @NotNull
    String gender;

    @NotNull
    String address;

    @NotNull
    String phone;

    String email;

    String dob;

    Integer age;

    Integer month;

    Integer day;

    String mobileBelongsTo;

    String mobileBelongsToName;

    @ManyToOne
    Initials initial;

    @OneToOne(mappedBy = "patient")
    IPDPatients ipd;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}
