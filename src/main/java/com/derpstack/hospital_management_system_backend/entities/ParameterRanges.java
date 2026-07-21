package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "parameter_ranges")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterRanges {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "parameter", nullable = false)
    Parameters parameter;

    Boolean active;

    String gender;

    @Column(name = "ageLowerYear", nullable = false)
    Integer ageLowerYear;

    @Column(name = "ageLowerMonth", nullable = false)
    Integer ageLowerMonth;

    @Column(name = "ageLowerDays", nullable = false)
    Integer ageLowerDays;

    @Column(name = "ageUpperYear", nullable = false)
    Integer ageUpperYear;

    @Column(name = "ageUpperMonth", nullable = false)
    Integer ageUpperMonth;

    @Column(name = "ageUpperDays", nullable = false)
    Integer ageUpperDays;

    @Column(name = "parameterMethod", nullable = false)
    String parameterMethod;

    @Column(name = "criticalLowerRange", nullable = false)
    String criticalLowerRange;

    @Column(name = "lowerRange", nullable = false)
    String lowerRange;

    @Column(name = "criticalUpperRange", nullable = false)
    String criticalUpperRange;

    @Column(name = "upperRange", nullable = false)
    String upperRange;

    @Column(name = "operateSign", nullable = false)
    String operateSign;

    @Column(name = "operateValue", nullable = false)
    String operateValue;

    @Column(name = "unitName", nullable = false)
    String unitName;

    @Column(name = "defaultValue", nullable = false)
    String defaultValue;

    @Column(name = "rangeSource", nullable = false)
    String rangeSource;

    @Column(name = "multipleRange", nullable = false)
    String multipleRange;

    @Column(name = "remarks", nullable = false)
    String remarks;


}