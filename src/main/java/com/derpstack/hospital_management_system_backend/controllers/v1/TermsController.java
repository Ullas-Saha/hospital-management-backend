package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.TermsAndConditionDTO;
import com.derpstack.hospital_management_system_backend.dto.TermsAndConditionsCreationRequest;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.TermsAndConditions;
import com.derpstack.hospital_management_system_backend.repositories.CompanyRepository;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.TermsAndConditionsRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tnc")
@Tag(
        name = "TnC Endpoint",
        description = "Used to manage Terms and Conditions for the application, including creation and retrieval of terms."
)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TermsController {
    CompanyUserRepository companyUserRepository;
    private final TermsAndConditionsRepository termsAndConditionsRepository;
    private final CompanyRepository companyRepository;

    @PostMapping("/")
    @Tag(description = "Create Terms and Conditions", name = "Create Terms and Conditions for a specific company")
    public ResponseEntity<?> createTerms(@RequestBody TermsAndConditionsCreationRequest request,
                                         Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Companies company = user.getCompany();

        if (company.getTermsAndConditions() != null) {
            TermsAndConditions termsAndConditions = company.getTermsAndConditions();
            termsAndConditions.setTermsAndConditions(request.getTermsAndConditions());
            termsAndConditions.setVersion(request.getVersion());

            termsAndConditionsRepository.save(termsAndConditions);

            return ResponseEntity.ok(TermsAndConditionDTO.fromEntity(termsAndConditions));
        }

        TermsAndConditions termsAndConditions = TermsAndConditions.builder()
                .company(company)
                .termsAndConditions(request.getTermsAndConditions())
                .version(request.getVersion())
                .build();

        TermsAndConditions savedTerms = termsAndConditionsRepository.save(termsAndConditions);
        company.setTermsAndConditions(savedTerms);
        companyRepository.save(company);

        return ResponseEntity.ok(TermsAndConditionDTO.fromEntity(savedTerms));
    }

    @GetMapping("/")
    @Tag(description = "Get Terms and Conditions", name = "Retrieve Terms and Conditions for a specific company")
    public ResponseEntity<?> getTerms(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Companies company = user.getCompany();

        return ResponseEntity.ok(TermsAndConditionDTO.fromEntity(company.getTermsAndConditions()));
    }
}
