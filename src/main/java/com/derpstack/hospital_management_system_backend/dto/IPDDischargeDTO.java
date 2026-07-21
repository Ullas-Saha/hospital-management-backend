package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDDischarge;

import java.sql.Timestamp;

public record IPDDischargeDTO(
        Integer id,
        IPDAdmissionDTO ipdAdmissionDTO,

//        For Dead Only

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

        String type,

        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static IPDDischargeDTO from (IPDDischarge entity) {
        return new IPDDischargeDTO(
                entity.getId(),
                IPDAdmissionDTO.from(entity.getIpdAdmission()),
                entity.getPrimaryCause(),
                entity.getSecondaryCause(),
                entity.getOthersSignificant(),
                entity.getDeathSummary(),
                entity.getProposedDischargeDate(),
                entity.getDischargeDate(),
                entity.getTypeOfDischarge(),
                entity.getRmo(),
                entity.getIsDischargeFinal(),
                entity.getDiagnosisTitle(),
                entity.getIcdCode(),
                entity.getDateOfFinalDiagnosis(),
                entity.getAdditionalNotes(),
                entity.getPastMedicalHistory(),
                entity.getPastSurgicalHistory(),
                entity.getFamilyHistory(),
                entity.getHospitalCourse(),
                entity.getProceduresDone(),
                entity.getGeneralCondition(),
                entity.getVitalsOnDischarge(),
                entity.getRemarks(),
                entity.getBp(),
                entity.getPulse(),
                entity.getTemperature(),
                entity.getRespiratoryRate(),
                entity.getSpo2(),
                entity.getPendingInvestigations(),
                entity.getPendingInvestigationsRemarks(),
                entity.getAdviceOnDischarge(),
                entity.getDietType(),
                entity.getDietAdditionalNotes(),
                entity.getActivity(),
                entity.getMedicationOnDischarge(),
                entity.getOnceOnlyMedicines(),
                entity.getFollowUp(),
                entity.getInCaseOfEmergency(),
                entity.getTransferOutSummary(),
                entity.getReasonForDischarge(),
                entity.getExplanationGivenToPatient(),
                entity.getSignedBy(),
                entity.getOthers(),
                entity.getType(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()

        );
    }
}
