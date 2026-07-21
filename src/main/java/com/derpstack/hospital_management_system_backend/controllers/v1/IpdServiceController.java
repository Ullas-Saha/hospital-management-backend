package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDAdmissionServiceAdditionRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.IPDAdmissionServiceMappingService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ipd/services")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IpdServiceController {
    IPDAdmissionServiceMappingService mappingService;
    CompanyUserRepository companyUserRepository;

    @GetMapping("/{admissionId}")
    public ResponseEntity<?> getServicesByAdmissionId(@PathVariable Integer admissionId) {
        return ResponseEntity.ok(mappingService.findAllByAdmissionId(admissionId));
    }

    @PostMapping("/{admissionId}")
    public ResponseEntity<?> addServicesToAdmission(@RequestBody IPDAdmissionServiceAdditionRequest request, @PathVariable Integer admissionId, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(mappingService.addServicesToAdmission(request, admissionId, user));
    }

    @DeleteMapping("/{mappingId}")
    public ResponseEntity<?> removeServiceFromAdmission(@PathVariable Integer mappingId) {
        mappingService.removeServiceFromAdmission(mappingId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{admissionId}/associate/{associateId}")
    public ResponseEntity<?> changeAndRemoveTestsAccordingToAssociate(@PathVariable Integer admissionId, @PathVariable Integer associateId, @RequestParam(required = false, defaultValue = "true") Boolean draftMode) {
        return ResponseEntity.ok(mappingService.changeAndRemoveServicesAccordingToAssociate(admissionId, associateId, draftMode));
    }
}
