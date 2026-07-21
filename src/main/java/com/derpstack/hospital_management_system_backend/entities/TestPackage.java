package com.derpstack.hospital_management_system_backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "test_package")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Setter
    Integer noOfDayStay;
    @Setter
    String details;
    @Setter
    String name;

    @ManyToOne
    @JsonIgnore
    Companies company;

    @JsonIgnore
    @OneToMany(mappedBy = "testPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    List<TestPackageTests> testMappings;

    @JsonIgnore
    @OneToMany(mappedBy = "testPackage", cascade = CascadeType.ALL, orphanRemoval = true)
    List<TestPackageAssociateCharges> associateCharges;

    @Setter
    Boolean active;
}
