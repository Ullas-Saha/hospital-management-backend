package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "parameter_formulas")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterFormulas {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    Integer id;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    Parameters parameters;
    String name;

    Boolean active;
}
