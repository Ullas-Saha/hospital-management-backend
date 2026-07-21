package com.derpstack.hospital_management_system_backend.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "test_parameter_children")
public class TestParameterChildren {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @NotNull
    Integer serialNumber;

    @NotNull
    Boolean active;

    @ManyToOne
    @JsonIgnore
    Tests parent;
    @ManyToOne
    Parameters child;
}
