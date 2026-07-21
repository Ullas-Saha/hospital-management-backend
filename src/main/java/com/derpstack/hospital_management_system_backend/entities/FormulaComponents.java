package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "formula_components")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@IdClass(FormulaComponentId.class)
public class FormulaComponents {
    @Setter
    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "test", nullable = false)
    Tests test;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_test", nullable = false)
    Tests parentTest;

    @Setter
    String alias;

    Boolean active;

}
