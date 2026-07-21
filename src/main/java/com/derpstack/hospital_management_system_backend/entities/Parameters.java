package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "parameters")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Parameters {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Departments subDepartment;

    @Setter
    String parameterName;
    @Setter
    String reportDisplayName;
    @Setter
    String method;
    @Setter
    String details;

    @ManyToOne
    Companies company;

    @NotNull
    String serviceType;

    @Setter
    @ColumnDefault("true")
    Boolean active;
}
