package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.DeptType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "departments")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Departments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Setter
    String name;

    @Enumerated
    DeptType deptType;

    @ManyToOne(fetch = FetchType.EAGER)
    @Setter
    Departments parent;

    @ManyToOne
    Companies owner;

    @Setter
    @ColumnDefault("true")
    Boolean active;
}
