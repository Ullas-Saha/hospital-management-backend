package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.TestType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;

@Setter
@Getter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tests_ranges")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestRanges {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String name;

    @NotNull
    String gender;

    Integer ageLowerYear ,
    ageLowerMonth ,
    ageLowerDays ,
    ageUpperYear ,
    ageUpperMonth ,
    ageUpperDays;

    String criticalLowerRange ,
    lowerRange ,
    criticalUpperRange ,
    upperRange ,
    operateSign ,
    operateValue ,
    unitName ,
    defaultValue ,
    rangeSource ,
    multipleRange ,
    remarks;
    @ManyToOne
    @JsonIgnore
    Tests test;

    @ColumnDefault("true")
    Boolean active;
}
