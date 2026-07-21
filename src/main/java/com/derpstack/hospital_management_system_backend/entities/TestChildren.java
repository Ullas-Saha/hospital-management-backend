package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "test_children")
public class TestChildren {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @NotNull
    Integer serialNumber;

    @NotNull
    Boolean active;

    @ManyToOne
    Tests parent;
    @ManyToOne
    Tests child;
    @ManyToOne
    TestParameterChildren parameters;
}
