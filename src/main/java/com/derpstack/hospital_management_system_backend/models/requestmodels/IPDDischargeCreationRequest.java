package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import jakarta.persistence.*;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.Date;

public record IPDDischargeCreationRequest(
    //Dead Ony for
    String primaryCause,
    String secondaryCause,
    String othersSignificant,
    String deathSummary,

    // General Discharge Info
    String proposedDischargeDate,
    String dischargeDate,
    String typeOfDischarge,
    String rmo,

    Boolean isDischargeFinal,

    // Final Diagnosis
    String diagnosisTitle,
    String icdCode,
    String dateOfFinalDiagnosis,
    String additionalNotes,

    // Relevant Medical / Surgical history
    String pastMedicalHistory,

    String pastSurgicalHistory,

    String familyHistory,

    String hospitalCourse,

    // Procedures Done (if you want to make it separate, use OneToMany, for now keep as text)
    String proceduresDone,

    // Condition on Discharge
    String generalCondition,

    String vitalsOnDischarge,

    String remarks,

    // Discharge Vitals
    String bp,
    String pulse,
    String temperature,
    String respiratoryRate,
    String spo2,

    // Investigation Pending
    String pendingInvestigations,

    String pendingInvestigationsRemarks,

    // Advice on Discharge
    String adviceOnDischarge,

    // Diet
    String dietType,
    String dietAdditionalNotes,

    // Activity
    String activity,

    // Medications
    String medicationOnDischarge,

    String onceOnlyMedicines,

    // Follow-up & Emergency
    String followUp,

    String inCaseOfEmergency,

    String transferOutSummary,

    String reasonForDischarge,

    String explanationGivenToPatient,

    String signedBy,

    String others,

    String type

) {
}
