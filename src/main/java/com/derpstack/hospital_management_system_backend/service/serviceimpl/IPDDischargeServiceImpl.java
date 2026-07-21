package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDDischargeCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.BedBookingTrackingRepository;
import com.derpstack.hospital_management_system_backend.repositories.BedRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDAdmissionRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDDischargeRepository;
import com.derpstack.hospital_management_system_backend.service.BedService;
import com.derpstack.hospital_management_system_backend.service.IPDDischargeService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDDischargeServiceImpl implements IPDDischargeService {

    IPDAdmissionRepository admissionRepository;
    IPDDischargeRepository dischargeRepository;
    BedRepository bedRepository;
    BedBookingTrackingRepository bedBookingTrackingRepository;
    BedService  bedService;


    @Override
    public List<IPDDischarge> getAll(Companies company) {
        return List.of();
    }

    @Override
    public IPDDischarge getById(@NonNull Integer admissionId) {

        return dischargeRepository.findByIpdAdmission_Id(admissionId).orElseThrow();
    }

    @Override
    public IPDDischarge createDischarge(IPDDischargeCreationRequest request, @NonNull Companies company, @NonNull Integer admissionId) {
        IPDAdmission admission = admissionRepository.findById(admissionId).orElseThrow();
        Bed currentBed = admission.getBed();


        IPDDischarge discharge = IPDDischarge.builder()
                .ipdAdmission(admission)
                .company(company)
                .proposedDischargeDate(request.proposedDischargeDate())
                .dischargeDate(request.dischargeDate())
                .typeOfDischarge(request.typeOfDischarge())
                .rmo(request.rmo())
                .isDischargeFinal(request.isDischargeFinal())
                .primaryCause(request.primaryCause())
                .secondaryCause(request.secondaryCause())
                .othersSignificant(request.othersSignificant())
                .deathSummary(request.deathSummary())
                .diagnosisTitle(request.diagnosisTitle())
                .icdCode(request.icdCode())
                .dateOfFinalDiagnosis(request.dateOfFinalDiagnosis())
                .additionalNotes(request.additionalNotes())
                .pastMedicalHistory(request.pastMedicalHistory())
                .pastSurgicalHistory(request.pastSurgicalHistory())
                .familyHistory(request.familyHistory())
                .hospitalCourse(request.hospitalCourse())
                .proceduresDone(request.proceduresDone())
                .generalCondition(request.generalCondition())
                .vitalsOnDischarge(request.vitalsOnDischarge())
                .remarks(request.remarks())
                .bp(request.bp())
                .pulse(request.pulse())
                .temperature(request.temperature())
                .respiratoryRate(request.respiratoryRate())
                .spo2(request.spo2())
                .pendingInvestigations(request.pendingInvestigations())
                .pendingInvestigationsRemarks(request.pendingInvestigationsRemarks())
                .adviceOnDischarge(request.adviceOnDischarge())
                .dietType(request.dietType())
                .dietAdditionalNotes(request.dietAdditionalNotes())
                .activity(request.activity())
                .medicationOnDischarge(request.medicationOnDischarge())
                .onceOnlyMedicines(request.onceOnlyMedicines())
                .followUp(request.followUp())
                .inCaseOfEmergency(request.inCaseOfEmergency())
                .transferOutSummary(request.transferOutSummary())
                .reasonForDischarge(request.reasonForDischarge())
                .explanationGivenToPatient(request.explanationGivenToPatient())
                .signedBy(request.signedBy())
                .others(request.others())
                .type(request.type())
                .build();

        IPDDischarge savedDischarge = dischargeRepository.save(discharge);
        List<BedBookingTracking> trackings = bedBookingTrackingRepository.findByIpdAdmission_Id(admissionId);

        for (BedBookingTracking tracking : trackings) {
            tracking.setActive(false);
        }
        bedBookingTrackingRepository.saveAll(trackings);

        if (request.isDischargeFinal() == true) {
            currentBed.setIsOccupied(false);
            bedRepository.save(currentBed);
            admission.setDischarged(true);
            admission.setDischargeDateTime(Timestamp.from(Instant.now()));
            admissionRepository.save(admission);
        }

        return savedDischarge;
    }

    @Override
    public IPDDischarge updateDischarge(IPDDischargeCreationRequest request, @NonNull Integer admissionId) {
        IPDDischarge discharge = dischargeRepository.findByIpdAdmission_Id(admissionId).orElseThrow();
        IPDAdmission admission = admissionRepository.findById(admissionId).orElseThrow();
        Bed currentBed = admission.getBed();

        // Update fields only if not null
        if (request.proposedDischargeDate() != null)
            discharge.setProposedDischargeDate(request.proposedDischargeDate());
        if (request.dischargeDate() != null) discharge.setDischargeDate(request.dischargeDate());
        if (request.typeOfDischarge() != null) discharge.setTypeOfDischarge(request.typeOfDischarge());
        if (request.rmo() != null) discharge.setRmo(request.rmo());
        if (request.isDischargeFinal() != null) discharge.setIsDischargeFinal(request.isDischargeFinal()); // enum

        if (request.primaryCause() != null) discharge.setPrimaryCause(request.primaryCause());
        if (request.secondaryCause() != null) discharge.setSecondaryCause(request.secondaryCause());
        if (request.othersSignificant() != null) discharge.setOthersSignificant(request.othersSignificant());
        if (request.deathSummary() != null) discharge.setDeathSummary(request.deathSummary());


        if (request.diagnosisTitle() != null) discharge.setDiagnosisTitle(request.diagnosisTitle());
        if (request.icdCode() != null) discharge.setIcdCode(request.icdCode());
        if (request.dateOfFinalDiagnosis() != null) discharge.setDateOfFinalDiagnosis(request.dateOfFinalDiagnosis());
        if (request.additionalNotes() != null) discharge.setAdditionalNotes(request.additionalNotes());

        if (request.pastMedicalHistory() != null) discharge.setPastMedicalHistory(request.pastMedicalHistory());
        if (request.pastSurgicalHistory() != null) discharge.setPastSurgicalHistory(request.pastSurgicalHistory());
        if (request.familyHistory() != null) discharge.setFamilyHistory(request.familyHistory());
        if (request.hospitalCourse() != null) discharge.setHospitalCourse(request.hospitalCourse());
        if (request.proceduresDone() != null) discharge.setProceduresDone(request.proceduresDone());

        if (request.generalCondition() != null) discharge.setGeneralCondition(request.generalCondition());
        if (request.vitalsOnDischarge() != null) discharge.setVitalsOnDischarge(request.vitalsOnDischarge());
        if (request.remarks() != null) discharge.setRemarks(request.remarks());

        if (request.bp() != null) discharge.setBp(request.bp());
        if (request.pulse() != null) discharge.setPulse(request.pulse());
        if (request.temperature() != null) discharge.setTemperature(request.temperature());
        if (request.respiratoryRate() != null) discharge.setRespiratoryRate(request.respiratoryRate());
        if (request.spo2() != null) discharge.setSpo2(request.spo2());

        if (request.pendingInvestigations() != null)
            discharge.setPendingInvestigations(request.pendingInvestigations());
        if (request.pendingInvestigationsRemarks() != null)
            discharge.setPendingInvestigationsRemarks(request.pendingInvestigationsRemarks());
        if (request.adviceOnDischarge() != null) discharge.setAdviceOnDischarge(request.adviceOnDischarge());

        if (request.dietType() != null) discharge.setDietType(request.dietType());
        if (request.dietAdditionalNotes() != null) discharge.setDietAdditionalNotes(request.dietAdditionalNotes());
        if (request.activity() != null) discharge.setActivity(request.activity());

        if (request.medicationOnDischarge() != null)
            discharge.setMedicationOnDischarge(request.medicationOnDischarge());
        if (request.onceOnlyMedicines() != null) discharge.setOnceOnlyMedicines(request.onceOnlyMedicines());

        if (request.followUp() != null) discharge.setFollowUp(request.followUp());
        if (request.inCaseOfEmergency() != null) discharge.setInCaseOfEmergency(request.inCaseOfEmergency());
        if (request.transferOutSummary() != null) discharge.setTransferOutSummary(request.transferOutSummary());

        if (request.reasonForDischarge() != null) discharge.setReasonForDischarge(request.reasonForDischarge());
        if (request.explanationGivenToPatient() != null)
            discharge.setExplanationGivenToPatient(request.explanationGivenToPatient());
        if (request.signedBy() != null) discharge.setSignedBy(request.signedBy());
        if (request.others() != null) discharge.setOthers(request.others());

        IPDDischarge savedDischarge = dischargeRepository.save(discharge);

        List<BedBookingTracking> trackings = bedBookingTrackingRepository.findByIpdAdmission_Id(admissionId);

        for (BedBookingTracking tracking : trackings) {
            tracking.setActive(false);
        }
        bedBookingTrackingRepository.saveAll(trackings);

        if (Boolean.TRUE.equals(request.isDischargeFinal())) {
            currentBed.setIsOccupied(false);
            bedRepository.save(currentBed);
            admission.setDischarged(true);
            admission.setDischargeDateTime(Timestamp.from(Instant.now()));
            admissionRepository.save(admission);
        }

        return savedDischarge;
    }

}
