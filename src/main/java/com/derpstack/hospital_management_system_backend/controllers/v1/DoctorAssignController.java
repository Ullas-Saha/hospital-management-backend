package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.DoctorAssignDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DoctorAssignCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctor-assign")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class DoctorAssignController {

    DoctorAssignRepository doctorAssignRepository;
    DoctorsRepository doctorsRepository;
    CompanyUserRepository companyUserRepository;
    DepartmentsRepository departmentsRepository;
    ReferralsRepository referralsRepository;

    @PostMapping("/{doctorId}")
    @Operation(description = "Create a doctor assign")
    public ResponseEntity<DoctorAssign> createDoctorAssign(@RequestBody DoctorAssignCreationRequest doctorAssign, @PathVariable Integer doctorId) {
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        Departments department = departmentsRepository.findById(doctorAssign.getDepartmentId()).orElseThrow();

        DoctorAssign assign = DoctorAssign.builder()
                .doctor(doctor)
                .applicableOnReport(doctorAssign.getApplicableOnReport())
                .applicableOnSign(doctorAssign.getApplicableOnSign())
                .bedSideTest(doctorAssign.getBedSideTest())
                .nonBedSideTest(doctorAssign.getNonBedSideTest())
                .applicationOnStamp(doctorAssign.getApplicationOnStamp())
                .doctorSpeciality(doctorAssign.getDoctorSpeciality())
                .dept(department)
                .build();

        doctorAssignRepository.save(assign);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{assignId}")
    @Operation(description = "Update a doctor assign")
    public ResponseEntity<DoctorAssignDTO> updateDoctorAssign(@PathVariable Integer assignId, @RequestBody DoctorAssignCreationRequest request) {
        DoctorAssign existingAssign = doctorAssignRepository.findById(assignId).orElseThrow();
        Departments department = request.getDepartmentId() == null ? null : departmentsRepository.findById(request.getDepartmentId()).orElse(null);

        if (request.getApplicableOnReport() != null) existingAssign.setApplicableOnReport(request.getApplicableOnReport());
        if (request.getApplicableOnSign() != null) existingAssign.setApplicableOnSign(request.getApplicableOnSign());
        if (request.getBedSideTest() != null) existingAssign.setBedSideTest(request.getBedSideTest());
        if (request.getNonBedSideTest() != null) existingAssign.setNonBedSideTest(request.getNonBedSideTest());
        if (request.getApplicationOnStamp() != null) existingAssign.setApplicationOnStamp(request.getApplicationOnStamp());
        if (request.getDoctorSpeciality() != null) existingAssign.setDoctorSpeciality(request.getDoctorSpeciality());
        if (department != null) existingAssign.setDept(department);
        List<Referrals> doctorReferrals = referralsRepository.findReferralsByDoctor(existingAssign.getDoctor());
        DoctorAssign savedAssign = doctorAssignRepository.save(existingAssign);
        return ResponseEntity.ok(DoctorAssignDTO.fromEntity(savedAssign, doctorReferrals));
    }

    @DeleteMapping("/{assignId}")
    @Operation(description = "Delete a doctor assign")
    public ResponseEntity<Void> deleteDoctorAssign(@PathVariable Integer assignId) {
        doctorAssignRepository.deleteById(assignId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{assignId}")
    @Operation(description = "Get a doctor assign")
    public ResponseEntity<?> getDoctorAssign(@PathVariable Integer assignId) {
        DoctorAssign doctorAssign = doctorAssignRepository.findById(assignId).orElseThrow();
        List<Referrals> doctorReferrals = referralsRepository.findReferralsByDoctor(doctorAssign.getDoctor());
        return ResponseEntity.ok(DoctorAssignDTO.fromEntity(doctorAssign, doctorReferrals));
    }

    @GetMapping
    @Operation(description = "Get all doctor assigns under logged in user company")
    public ResponseEntity<?> getAllDoctorAssignsUserACompany(Authentication authentication, @RequestParam(name = "limit", defaultValue = "10") Integer limit, @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<DoctorAssign> doctorAssigns = doctorAssignRepository.findByDoctor_CompanyUser_Company(companyUser.getCompany(), PageRequest.of(offset, limit));
        return ResponseEntity.ok(doctorAssigns.getContent().stream().map(x -> {
            List<Referrals> doctorReferrals = referralsRepository.findReferralsByDoctor(x.getDoctor());
            return DoctorAssignDTO.fromEntity(x, doctorReferrals);
        }).toList());
    }
}