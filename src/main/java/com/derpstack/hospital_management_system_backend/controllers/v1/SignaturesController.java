package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.models.requestmodels.SignatureCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/signatures")
@RequiredArgsConstructor
@Tag(
        name = "Signatures Related Endpoints",
        description = "Endpoints used by masters to create, delete and get signatures"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class SignaturesController {
    private final SignaturesRepository signaturesRepository;
    private final CompanyUserRepository companyUserRepository;
    private final DoctorsRepository doctorsRepository;

    @GetMapping("/")
    @Operation(description = "Get All Signatures under the company of the token owner")
    ResponseEntity<?> getSignatures(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers userOpt = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Signatures> signatures = signaturesRepository.findByCompany(userOpt.getCompany(), PageRequest.of(offset, limit, Sort.by("id").ascending()));
        return ResponseEntity.ok(signatures.getContent());
    }

    @PostMapping("/{id}")
    @Operation(description = "Create Signatures under the company of the token owner")
    ResponseEntity<?> createSignature(Authentication authentication, @RequestBody SignatureCreationRequest request, @PathVariable Integer id) {
        CompanyUsers userOpt = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Signatures signature = Signatures.builder()
                .signature(request.getSignature())
                .company(userOpt.getCompany())
                .build();

        signaturesRepository.save(signature);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Delete a signature identified by it's signature ID")
    @DeleteMapping("/{signatureId}")
    ResponseEntity<?> deleteSignature(@PathVariable Integer signatureId) {
        Optional<Signatures> signaturesOptional = signaturesRepository.findById(signatureId);

        if (signaturesOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        signaturesRepository.delete(signaturesOptional.get());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{signatureId}/enable")
    @Operation(description = "Enable a signature identified by it's signature ID")
    ResponseEntity<?> enableSignature(@PathVariable Integer signatureId) {
        Signatures signaturesOptional = signaturesRepository.findById(signatureId).orElseThrow();
        signaturesOptional.setActive(true);
        signaturesRepository.save(signaturesOptional);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{signatureId}/disable")
    @Operation(description = "Disable a signature identified by it's signature ID")
    ResponseEntity<?> disableSignature(@PathVariable Integer signatureId) {
        Signatures signaturesOptional = signaturesRepository.findById(signatureId).orElseThrow();
        signaturesOptional.setActive(false);
        signaturesRepository.save(signaturesOptional);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(false).build());
    }
}
