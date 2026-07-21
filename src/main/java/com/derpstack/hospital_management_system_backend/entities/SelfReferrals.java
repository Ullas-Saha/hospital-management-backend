package com.derpstack.hospital_management_system_backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Entity
@Table(name = "self_referrals")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SelfReferrals {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Departments department;

    @ManyToOne
    Departments subDepartment;

    @ManyToOne
    Tests test;

    @ManyToOne
    Companies company;

    Double value;

    @ManyToMany(mappedBy = "selfReferrals")
    @JsonIgnore
    Set<Referrals> referrals;
}
