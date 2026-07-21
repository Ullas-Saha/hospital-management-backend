package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;

import java.util.List;

@Entity
@Table(name = "tests")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Tests {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;
    Boolean singlePageReport,
            headingFlag,
            packageFlag,
            formatBasedReport,
            outsource,
            serviceHomeAvailable;

    @Setter
    @ColumnDefault("true")
    Boolean active;

    @Enumerated(EnumType.STRING)
    ServiceType serviceType;
    String gender,
            serviceName,
            diagnosticReportDisplayName,
            globalServiceName,
            departmentType,
            details,
            method,
            standardTurnAroundTime,
            rangeSource,
            precaution,
            instructionForPatient;

    @Setter
    @Column(columnDefinition = "TEXT")
    String reportTemplate;
    
    Integer testSequence,
            daysForReporting;

    @ManyToOne
    Departments department;

    @ManyToOne
    Companies company;

    @OneToMany
    List<TestCharges> testCharges;
}
