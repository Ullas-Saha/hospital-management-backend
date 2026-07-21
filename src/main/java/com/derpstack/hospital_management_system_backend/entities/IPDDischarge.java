package com.derpstack.hospital_management_system_backend.entities;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.Date;

@Entity
@Table(name = "ipd_discharge")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDDischarge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @OneToOne
    IPDAdmission ipdAdmission;

    //    For Death
    @Column(columnDefinition = "TEXT")
    String  primaryCause;
    @Column(columnDefinition = "TEXT")
    String secondaryCause;
    @Column(columnDefinition = "TEXT")
    String othersSignificant;
    @Column(columnDefinition = "TEXT")
    String deathSummary;

    // General Discharge Info
    String proposedDischargeDate;
    String dischargeDate;
    String typeOfDischarge;
    String rmo;

    @Builder.Default
    Boolean isDischargeFinal = false;

    // Final Diagnosis
    String diagnosisTitle;
    String icdCode;
    String dateOfFinalDiagnosis;
    @Column(columnDefinition = "TEXT")
    String additionalNotes;

    // Relevant Medical / Surgical history
    @Column(columnDefinition = "TEXT")
    String pastMedicalHistory;

    @Column(columnDefinition = "TEXT")
    String pastSurgicalHistory;

    @Column(columnDefinition = "TEXT")
    String familyHistory;

    @Column(columnDefinition = "TEXT")
    String hospitalCourse;

    // Procedures Done (if you want to make it separate, use OneToMany, for now keep as text)
    @Column(columnDefinition = "TEXT")
    String proceduresDone;

    // Condition on Discharge
    @Column(columnDefinition = "TEXT")
    String generalCondition;

    @Column(columnDefinition = "TEXT")
    String vitalsOnDischarge;

    @Column(columnDefinition = "TEXT")
    String remarks;

    // Discharge Vitals
    String bp;
    String pulse;
    String temperature;
    String respiratoryRate;
    String spo2;

    // Investigation Pending
    @Column(columnDefinition = "TEXT")
    String pendingInvestigations;

    @Column(columnDefinition = "TEXT")
    String pendingInvestigationsRemarks;

    // Advice on Discharge
    @Column(columnDefinition = "TEXT")
    String adviceOnDischarge;

    // Diet
    String dietType;
    @Column(columnDefinition = "TEXT")
    String dietAdditionalNotes;

    // Activity
    @Column(columnDefinition = "TEXT")
    String activity;

    // Medications
    @Column(columnDefinition = "TEXT")
    String medicationOnDischarge;

    @Column(columnDefinition = "TEXT")
    String onceOnlyMedicines;

    // Follow-up & Emergency
    @Column(columnDefinition = "TEXT")
    String followUp;

    @Column(columnDefinition = "TEXT")
    String inCaseOfEmergency;

    @Column(columnDefinition = "TEXT")
    String transferOutSummary;

    // Discharge Against Medical Advice (DAMA)
    @Column(columnDefinition = "TEXT")
    String reasonForDischarge;

    @Column(columnDefinition = "TEXT")
    String explanationGivenToPatient;

    String signedBy;

    @Column(columnDefinition = "TEXT")
    String others;

    String type;

    @ManyToOne
    Companies company;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}
