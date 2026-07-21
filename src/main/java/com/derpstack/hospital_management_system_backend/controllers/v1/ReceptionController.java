package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.MinimalTestBookingDTO;
import com.derpstack.hospital_management_system_backend.dto.PatientInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.ReceptionAnalysisReport;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.PatientCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.BookingRecordTestsService;
import com.derpstack.hospital_management_system_backend.service.ReceptionService;
import com.derpstack.hospital_management_system_backend.service.TestBookingsService;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reception")
@RequiredArgsConstructor
@Tag(
        name = "Reception Related Endpoints",
        description = "Endpoints used to create, delete and get patient sample records"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReceptionController {
    CompanyUserRepository companyUserRepository;
    PatientsRepository patientsRepository;
    TestBookingsRepository testBookingsRepository;
    InitialsRepository initialsRepository;
    private final ReceptionService receptionService;

    @PostMapping("/only/patient")
    @Tag(name = "Reception Record Creation", description = "Creates a new patient")
    ResponseEntity<?> createPatient(Authentication authentication, @RequestBody PatientCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        if (request.getName() == null || request.getName().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required");
        }

        if (request.getPhone() == null || request.getPhone().isEmpty()) {
            return ResponseEntity.badRequest().body("Phone number is required");
        }

        if (request.getMobileBelongsTo() == null || request.getMobileBelongsTo().isEmpty()) {
            return ResponseEntity.badRequest().body("Mobile Belongs to is required");
        }

        if (request.getGender() == null || request.getGender().isEmpty()) {
            return ResponseEntity.badRequest().body("Gender is required");
        }

        if (request.getAddress() == null || request.getAddress().isEmpty()) {
            return ResponseEntity.badRequest().body("Date of Birth is required");
        }

        if (request.getInitialId() == null) {
            return ResponseEntity.badRequest().body("Initial is required");
        }

        if (patientsRepository.existsByCompanyAndPhoneAndMobileBelongsTo(user.getCompany(), request.getPhone(), "SELF")) {
            return ResponseEntity.badRequest().body("Patient with this phone number already exists with a self mobile belongs to");
        }

        Patients newPatient = Patients.builder()
                .company(user.getCompany())
                .name(request.getName())
                .gender(request.getGender())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .dob(request.getDob())
                .age(request.getAge())
                .month(request.getMonth())
                .day(request.getDay())
                .mobileBelongsTo(request.getMobileBelongsTo())
                .mobileBelongsToName(request.getMobileBelongsToName())
                .initial(initialsRepository.findById(request.getInitialId()).orElseThrow())
                .build();

        Patients savedPatients = patientsRepository.save(newPatient);
        savedPatients.setRegId(IdBuilderUtil.makePatientId(savedPatients));

        return ResponseEntity.ok(PatientInfoDTO.fromPatient(patientsRepository.save(savedPatients)));
    }

    @GetMapping("/bookings")
    @Tag(name = "Reception Record Fetching", description = "Fetches all the reception records")
    ResponseEntity<?> getReceptionRecords(Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<MinimalTestBookingDTO> dtoList = testBookingsRepository.findTestBookingsByCompanyAndCreatedAtBetween(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate), PageRequest.of(offset, limit))
                .getContent()
                .stream()
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
                .map(MinimalTestBookingDTO::fromTestBookings)
                .toList();
        return ResponseEntity.ok(dtoList);
    }

    @GetMapping("/patients")
    @Tag(name = "Patient Fetching", description = "Fetches all patients")
    ResponseEntity<?> getPatients(Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) String phone) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<PatientInfoDTO> patients =
                phone != null ?
                        patientsRepository.findPatientsByCompanyAndPhone(user.getCompany(), phone, PageRequest.of(offset, limit)).getContent().stream().map(PatientInfoDTO::fromPatient).toList() :
                        patientsRepository.findPatientsByCompany(user.getCompany(), PageRequest.of(offset, limit)).getContent().stream().map(PatientInfoDTO::fromPatient).toList();
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/analysis")
    ResponseEntity<?> getReceptionAnalysis(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        ReceptionAnalysisReport bookings = receptionService.getReceptionAnalysisReport(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate));
        return ResponseEntity.ok(bookings);
    }
}
