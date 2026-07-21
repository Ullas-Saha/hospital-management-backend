package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.SampleInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.models.requestmodels.SampleCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.MasterRepository;
import com.derpstack.hospital_management_system_backend.repositories.SamplesRepository;
import com.derpstack.hospital_management_system_backend.repositories.UserPassRepository;
import com.derpstack.hospital_management_system_backend.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/samples")
@RequiredArgsConstructor
@Tag(
        name = "Samples Related Endpoints",
        description = "Endpoints used by masters to create, delete and get samples"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class SampleController {
    CompanyUserRepository companyUserRepository;
    SamplesRepository samplesRepository;

    @GetMapping("/")
    @Operation(description = "Get All Samples under the company of the token owner")
    ResponseEntity<?> getSamples(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers userOpt = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Samples> samples = samplesRepository.findByCompany(userOpt.getCompany(), PageRequest.of(offset, limit));
        return ResponseEntity.ok(samples.getContent().stream().map(SampleInfoDTO::fromSample));
    }

    @PostMapping("/")
    @Operation(description = "Create Samples under the company of the token owner")
    ResponseEntity<?> createSample(Authentication authentication, @RequestBody SampleCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Samples machine = Samples.builder()
                .name(request.getName())
                .company(user.getCompany())
                .vileDetail(request.getVileDetail())
                .active(true)
                .build();

        samplesRepository.save(machine);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Delete a sample identified by it's sample ID")
    @DeleteMapping("/{sampleId}")
    ResponseEntity<?> deleteSample( @PathVariable Integer sampleId) {
        Optional<Samples> samplesOptional = samplesRepository.findById(sampleId);
        if (samplesOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        samplesRepository.delete(samplesOptional.get());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{sampleId}/enable")
    @Operation(description = "Enable a sample")
    ResponseEntity<?> enableSample(@PathVariable Integer sampleId) {
        Samples sampleOpt = samplesRepository.findById(sampleId).orElseThrow();
        sampleOpt.setActive(true);
        samplesRepository.save(sampleOpt);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{sampleId}/disable")
    @Operation(description = "Disable a sample")
    ResponseEntity<?> disableSample(@PathVariable Integer sampleId) {
        Samples sampleOpt = samplesRepository.findById(sampleId).orElseThrow();
        sampleOpt.setActive(false);
        samplesRepository.save(sampleOpt);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled samples under the company of the token owner")
    ResponseEntity<?> getEnabledSamples(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Samples> results = samplesRepository.findByCompanyAndActive(user.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map(SampleInfoDTO::fromSample));
    }
}
