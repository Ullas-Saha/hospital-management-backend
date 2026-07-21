package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.IPDAdmissionDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.exceptions.ActiveAdmissionAlreadyExistsException;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDAdmissionCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.IPDAdmissionService;
import com.derpstack.hospital_management_system_backend.specifications.AdmissionSpecification;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDAdmissionServiceImpl implements IPDAdmissionService {

    IPDAdmissionRepository ipdAdmissionRepository;
    BedRepository bedRepository;
    AssociatesRepository associatesRepository;
    DoctorsRepository doctorsRepository;
    PatientsRepository patientsRepository;
    BedBookingTrackingRepository bedBookingTrackingRepository;

    @Override
    public PaginatedResponse<IPDAdmissionDTO> getAllAdmission(String mixedSearch, Boolean active, Boolean discharged, Timestamp startDate, Timestamp endDate, Companies company, Integer offset, Integer limit) {
        Page<IPDAdmission> admissions = ipdAdmissionRepository.findAll(AdmissionSpecification.filterByCriteria(mixedSearch, active, discharged, startDate, endDate, company), PageRequest.of(offset, limit, Sort.by("createdAt").descending()));

        return new PaginatedResponse<>(
                admissions.getTotalPages(),
                admissions.getTotalElements(),
                admissions.getNumber(),
                admissions.getSize(),
                admissions.getContent().stream().map(IPDAdmissionDTO::from).toList()
        );
    }

    @Override
    public IPDAdmission getById(@NonNull Integer admissionId) {
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IPDAdmission registerAdmission(IPDAdmissionCreationRequest request, @NonNull Integer patientId, Companies company) {
        Patients patients = patientsRepository.findById(patientId).orElseThrow();
        Bed bed = bedRepository.findById(request.bedId()).orElseThrow();
        Associates associate = associatesRepository.findById(request.associateId()).orElseThrow();

        Associates provider = null;
        if (request.providerId() != null) {
            provider = associatesRepository.findById(request.providerId()).orElseThrow();
        }

        Doctors doctorFirst = null;
        if (request.doctorInChargeFirstId() != null) {
            doctorFirst = doctorsRepository.findById(request.doctorInChargeFirstId()).orElseThrow(() -> new RuntimeException("Doctor not found with id: " + request.doctorInChargeFirstId()));
        }

        Doctors doctorSecond = null;
        if (request.doctorInChargeSecondId() != null) {
            doctorSecond = doctorsRepository.findById(request.doctorInChargeSecondId()).orElseThrow(() -> new RuntimeException("Doctor not found with id: " + request.doctorInChargeSecondId()));
        }

        if (ipdAdmissionRepository.existsByPatients(patients) && !ipdAdmissionRepository.existsByPatientsAndDischargedTrue(patients)) {
            throw new ActiveAdmissionAlreadyExistsException("Patient is already admitted and not discharged yet.");
        }

        IPDAdmission ipdAdmission = IPDAdmission.builder()
                .admittedByName(request.admittedByName())
                .admittedByPhone(request.admittedByPhone())
                .patients(patients)
                .discharged(false)
                .bed(bed)
                .associates(associate)
                .provider(provider)
                .doctorInChargeFirst(doctorFirst)
                .doctorInChargeSecond(doctorSecond)
                .provisionalDiagnosis(request.provisionalDiagnosis())
                .priority(request.priority())
                .referredFrom(request.referredFrom())
                .inHouseRemarks(request.inHouseRemarks())
                .remarks(request.remarks())
                .foodHabits(request.foodHabits())
                .vip(request.vip())
                .company(company)
                .build();

        IPDAdmission saveAdmission = ipdAdmissionRepository.save(ipdAdmission);
        saveAdmission.setAdmissionId(IdBuilderUtil.makeAdmissionId(saveAdmission));

        // Update Bed to occupied
        bed.setIsOccupied(true);
        bedRepository.save(bed);

        // Added to also Bed tracking records
        BedBookingTracking bedBookingTracking = BedBookingTracking.builder()
                .bed(bed)
                .ipdAdmission(saveAdmission)
                .active(true)
                .reason("Firs Allot On Booking Time From Reception")
                .build();
        bedBookingTrackingRepository.save(bedBookingTracking);

        return ipdAdmissionRepository.save(saveAdmission);
    }

    @Override
    public IPDAdmission updateAdmission(IPDAdmissionCreationRequest request, @NonNull Integer admissionId) {
        // Find existing admission
        IPDAdmission ipdAdmission = ipdAdmissionRepository.findById(admissionId)
                .orElseThrow(() -> new RuntimeException("Admission not found with id: " + admissionId));


        // Update bed if provided
        if (request.bedId() != null) {
            Bed bed = bedRepository.findById(request.bedId())
                    .orElseThrow(() -> new RuntimeException("Bed not found with id: " + request.bedId()));
            ipdAdmission.setBed(bed);
        }

        // Update associate if provided
        if (request.associateId() != null) {
            Associates associate = associatesRepository.findById(request.associateId())
                    .orElseThrow(() -> new RuntimeException("Associate not found with id: " + request.associateId()));
            ipdAdmission.setAssociates(associate);
        }

        // Update provider if provided
        if (request.providerId() != null) {
            Associates provider = associatesRepository.findById(request.providerId())
                    .orElseThrow(() -> new RuntimeException("Provider not found with id: " + request.providerId()));
            ipdAdmission.setProvider(provider);
        }

        // Update doctors if provided
        if (request.doctorInChargeFirstId() != null) {
            Doctors doctorFirst = doctorsRepository.findById(request.doctorInChargeFirstId())
                    .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + request.doctorInChargeFirstId()));
            ipdAdmission.setDoctorInChargeFirst(doctorFirst);
        }

        if (request.doctorInChargeSecondId() != null) {
            Doctors doctorSecond = doctorsRepository.findById(request.doctorInChargeSecondId())
                    .orElseThrow(() -> new RuntimeException("Doctor not found with id: " + request.doctorInChargeSecondId()));
            ipdAdmission.setDoctorInChargeSecond(doctorSecond);
        }

        // Update other details if provided
        if (request.admittedByName() != null) ipdAdmission.setAdmittedByName(request.admittedByName());
        if (request.admittedByPhone() != null) ipdAdmission.setAdmittedByPhone(request.admittedByPhone());
        if (request.provisionalDiagnosis() != null)
            ipdAdmission.setProvisionalDiagnosis(request.provisionalDiagnosis());
        if (request.priority() != null) ipdAdmission.setPriority(request.priority());
        if (request.referredFrom() != null) ipdAdmission.setReferredFrom(request.referredFrom());
        if (request.inHouseRemarks() != null) ipdAdmission.setInHouseRemarks(request.inHouseRemarks());
        if (request.remarks() != null) ipdAdmission.setRemarks(request.remarks());
        if (request.foodHabits() != null) ipdAdmission.setFoodHabits(request.foodHabits());
        if (request.vip() != null) ipdAdmission.setVip(request.vip());

        // Save updated admission
        return ipdAdmissionRepository.save(ipdAdmission);
    }

    @Override
    @Transactional(readOnly = true)
    public IPDAdmissionDTO getAdmissionById(@NonNull Integer admissionId) {
        return IPDAdmissionDTO.from(ipdAdmissionRepository.getReferenceById(admissionId));
    }
}
