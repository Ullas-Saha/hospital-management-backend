package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.service.RadiologyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/radiology")
@RequiredArgsConstructor
@Tag(
        name = "Radiology Related Endpoints",
        description = "Endpoints for radiology related services"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RadiologyController {
    CompanyUserRepository companyUserRepository;
    private final RadiologyService radiologyService;

    @GetMapping("/analysis")
    @Tag(name = "Radiology Analysis", description = "Get radiology analysis report")
    public ResponseEntity<?> getRadiologyAnalysis(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(radiologyService.getRadiologyAnalysisReport(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate)));
    }
}
