package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.IPDPatients;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDPatientCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.IPDPatientsRepository;
import com.derpstack.hospital_management_system_backend.repositories.PatientsRepository;
import com.derpstack.hospital_management_system_backend.service.IPDPatientsService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class IPDPatientsServiceImpl implements IPDPatientsService {
IPDPatientsRepository ipdPatientsRepository;
PatientsRepository patientsRepository;


    @Override
    public IPDPatients getIPDPatient(@NonNull Integer patientId) {
        Patients existingPatient = patientsRepository.findById(patientId).orElseThrow();

        return existingPatient.getIpd();
    }

    @Override
    public IPDPatients createIPDPatient(IPDPatientCreationRequest request,@NonNull Integer patientId) {
        Patients existingPatient = patientsRepository.findById(patientId).orElseThrow();

        IPDPatients patient = IPDPatients.builder()
                .patient(existingPatient)
                .maritalStatus(request.maritalStatus())
                .height(request.height())
                .weight(request.weight())
                .bloodGroup(request.bloodGroup())
                .nationality(request.nationality())
                .race(request.race())
                .religion(request.religion())
                .education(request.education())
                .occupation(request.occupation())
                .aadhaarNo(request.aadhaarNo())
                .panNo(request.panNo())
                .voterNo(request.voterNo())
                .presentAddress(request.presentAddress())
                .presentPO(request.presentPO())
                .presentPS(request.presentPS())
                .presentPINCode(request.presentPINCode())
                .parmanentAddress(request.parmanentAddress())
                .parmanentPO(request.parmanentPO())
                .parmanentPS(request.parmanentPS())
                .parmanentPINCode(request.parmanentPINCode())
                .kinName1(request.kinName1())
                .kinRelation1(request.kinRelation1())
                .kinPhone1(request.kinPhone1())
                .kinAddress1(request.kinAddress1())
                .kinName2(request.kinName2())
                .kinRelation2(request.kinRelation2())
                .kinPhone2(request.kinPhone2())
                .kinAddress2(request.kinAddress2())
                .build();

        return ipdPatientsRepository.save(patient);
    }

    @Override
    public IPDPatients updateIPDPatient(IPDPatientCreationRequest request, @NonNull Integer patientId) {
        Patients existingPatient = patientsRepository.findById(patientId).orElseThrow();
        IPDPatients patientIPD = existingPatient.getIpd();

        if (patientIPD == null) throw new IllegalArgumentException("IPD record not found for patientId: " + patientId);


        if (request.maritalStatus() != null) patientIPD.setMaritalStatus(request.maritalStatus());
        if (request.height() != null) patientIPD.setHeight(request.height());
        if (request.weight() != null) patientIPD.setWeight(request.weight());
        if (request.bloodGroup() != null) patientIPD.setBloodGroup(request.bloodGroup());
        if (request.nationality() != null) patientIPD.setNationality(request.nationality());
        if (request.race() != null) patientIPD.setRace(request.race());
        if (request.religion() != null) patientIPD.setReligion(request.religion());
        if (request.education() != null) patientIPD.setEducation(request.education());
        if (request.occupation() != null) patientIPD.setOccupation(request.occupation());
        if (request.aadhaarNo() != null) patientIPD.setAadhaarNo(request.aadhaarNo());
        if (request.panNo() != null) patientIPD.setPanNo(request.panNo());
        if (request.voterNo() != null) patientIPD.setVoterNo(request.voterNo());
        if (request.presentAddress() != null) patientIPD.setPresentAddress(request.presentAddress());
        if (request.presentPO() != null) patientIPD.setPresentPO(request.presentPO());
        if (request.presentPS() != null) patientIPD.setPresentPS(request.presentPS());
        if (request.presentPINCode() != null) patientIPD.setPresentPINCode(request.presentPINCode());
        if (request.parmanentAddress() != null) patientIPD.setParmanentAddress(request.parmanentAddress());
        if (request.parmanentPO() != null) patientIPD.setParmanentPO(request.parmanentPO());
        if (request.parmanentPS() != null) patientIPD.setParmanentPS(request.parmanentPS());
        if (request.parmanentPINCode() != null) patientIPD.setParmanentPINCode(request.parmanentPINCode());

        if (request.kinName1() != null) patientIPD.setKinName1(request.kinName1());
        if (request.kinRelation1() != null) patientIPD.setKinRelation1(request.kinRelation1());
        if (request.kinPhone1() != null) patientIPD.setKinPhone1(request.kinPhone1());
        if (request.kinAddress1() != null) patientIPD.setKinAddress1(request.kinAddress1());

        if (request.kinName2() != null) patientIPD.setKinName2(request.kinName2());
        if (request.kinRelation2() != null) patientIPD.setKinRelation2(request.kinRelation2());
        if (request.kinPhone2() != null) patientIPD.setKinPhone2(request.kinPhone2());
        if (request.kinAddress2() != null) patientIPD.setKinAddress2(request.kinAddress2());

        return ipdPatientsRepository.save(patientIPD);
    }


    @Override
    public void deleteIPDPatient() {

    }
}
