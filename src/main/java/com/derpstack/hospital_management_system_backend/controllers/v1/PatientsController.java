package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.PatientHistoryDTO;
import com.derpstack.hospital_management_system_backend.dto.PatientInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.PatientUpdateRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.specifications.PatientsSpecification;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(
        name = "Patients Related Endpoints",
        description = "Endpoints used to get, update and delete patient sample records"
)
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class PatientsController {
    CompanyUserRepository companyUserRepository;
    InitialsRepository initialsRepository;
    ReportEntryRepository reportEntryRepository;
    TestsRepository testsRepository;
    PatientsRepository patientsRepository;

    @GetMapping("/")
    public ResponseEntity<?> getAllPatients(
            @RequestParam(name = "regId", required = false) String regId,
            @RequestParam(name = "code", required = false) String code,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "gender", required = false) String gender,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "phone", required = false) String phone,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "dob", required = false) String dob,
            @RequestParam(name = "age", required = false) Integer age,
            @RequestParam(name = "month", required = false) Integer month,
            @RequestParam(name = "day", required = false) Integer day,
            @RequestParam(name = "mobileBelongsTo", required = false) String mobileBelongsTo,
            @RequestParam(name = "mobileBelongsToName", required = false) String mobileBelongsToName,

            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") Integer offset,

            Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Specification<Patients> specification = PatientsSpecification.filterByCriteria(
                regId, companyUser.getCompany().getId(), code, name, gender, address, phone, email, dob, age, month, day, mobileBelongsTo, mobileBelongsToName
        );

        Page<Patients> patientsPage = patientsRepository.findAll(
                specification,
                PageRequest.of(offset, limit, Sort.by("name").ascending())
        );

        return ResponseEntity.ok(
                new PaginatedResponse<>(
                        patientsPage.getTotalPages(),
                        patientsPage.getTotalElements(),
                        patientsPage.getNumber(),
                        patientsPage.getSize(),
                        patientsPage.getContent().stream().map(PatientInfoDTO::fromPatient).toList()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePatient(
            @PathVariable("id") Integer id,
            @RequestBody PatientUpdateRequest updateRequest,
            Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Patients patient = patientsRepository.findByIdAndCompany(id, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        if (updateRequest.getInitialId() != null) {
            Initials initial = initialsRepository.findById(updateRequest.getInitialId()).orElseThrow();
            patient.setInitial(initial);
        }

        if (updateRequest.getCode() != null) patient.setCode(updateRequest.getCode());
        if (updateRequest.getName() != null) patient.setName(updateRequest.getName());
        if (updateRequest.getGender() != null) patient.setGender(updateRequest.getGender());
        if (updateRequest.getAddress() != null) patient.setAddress(updateRequest.getAddress());
        if (updateRequest.getDob() != null) patient.setDob(updateRequest.getDob());
        if (updateRequest.getPhone() != null) patient.setPhone(updateRequest.getPhone());
        if (updateRequest.getEmail() != null) patient.setEmail(updateRequest.getEmail());
        if (updateRequest.getAge() != null) patient.setAge(updateRequest.getAge());
        if (updateRequest.getMonth() != null) patient.setMonth(updateRequest.getMonth());
        if (updateRequest.getDay() != null) patient.setDay(updateRequest.getDay());
        if (updateRequest.getRegId() != null) patient.setRegId(updateRequest.getRegId());
        if (updateRequest.getMobileBelongsTo() != null) patient.setMobileBelongsTo(updateRequest.getMobileBelongsTo());
        if (updateRequest.getMobileBelongsToName() != null) patient.setMobileBelongsToName(updateRequest.getMobileBelongsToName());

        patientsRepository.save(patient);

        return ResponseEntity.ok(PatientInfoDTO.fromPatient(patient));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePatient(
            @PathVariable("id") Integer id,
            Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Patients patient = patientsRepository.findByIdAndCompany(id, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        patientsRepository.delete(patient);

        return ResponseEntity.ok("Patient deleted successfully");
    }

    @GetMapping("/history/{patientId}/{testId}")
    public ResponseEntity<?> getPatientHistory(
            @PathVariable("patientId") Integer patientId,
            @PathVariable("testId") Integer testId,
            Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Patients patient = patientsRepository.findByIdAndCompany(patientId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        Tests test = testsRepository.findByIdAndCompany(testId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Test not found"));
        List<ReportEntries> reportEntries = reportEntryRepository.findReportEntriesByRecord_PatientAndTestAndRecord_CompanyAndValueNotNull(
                patient,
                test,
                companyUser.getCompany()
        );

        if (reportEntries.isEmpty()) {
            return ResponseEntity.ok(
                    PatientHistoryDTO.builder()
                            .patientId(patientId)
                            .testId(testId)
                            .patientName(patient.getName())
                            .testName(test.getServiceName())
                            .history(new ArrayList<>()
                            ).build()
            );
        }

        return ResponseEntity.ok(
                PatientHistoryDTO.from(reportEntries)
        );
    }
}
