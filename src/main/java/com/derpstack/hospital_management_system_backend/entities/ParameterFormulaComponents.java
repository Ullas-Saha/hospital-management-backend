package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.repository.query.Param;

@Entity
@Table(name = "parameter_formula_components")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@IdClass(ParameterFormulaComponentId.class)
public class ParameterFormulaComponents {
    @Setter
    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "parameter", nullable = false)
    Parameters parameter;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_parameter", nullable = false)
    Parameters parentParameter;

    @Setter
    String alias;

    Boolean active;

}
