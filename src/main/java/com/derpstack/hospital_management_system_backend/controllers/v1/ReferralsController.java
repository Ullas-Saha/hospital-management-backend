package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.GlobalReferralDTO;
import com.derpstack.hospital_management_system_backend.dto.SelfReferralInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.GlobalReferralCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.ReferralCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.SelfReferralCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.ReferralManagementService;
import com.derpstack.hospital_management_system_backend.specifications.GlobalReferralsSpecification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/referrals")
@RequiredArgsConstructor
@Tag(name = "Referral Endpoints", description = "Endpoints mainly used to get, create, delete referrals")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Transactional
public class ReferralsController {
    CompanyUserRepository companyUserRepository;
    ReferralsRepository referralsRepository;
    MarketExecRepository marketExecRepository;
    GlobalReferralsRepository globalReferralsRepository;
    SelfReferralsRepository selfReferralsRepository;
    DepartmentsRepository departmentsRepository;
    TestsRepository testsRepository;
    ReferralManagementService referralManagementService;

    @PostMapping("/global/{referralId}")
    @Operation(description = "Create Global Referral under Global Referrals")
    public ResponseEntity<?> addGlobalReferral( @PathVariable Integer referralId) {
        referralManagementService.addReferralToGlobalReferral(referralId);
        return ResponseEntity.ok().build();
    }

//    @DeleteMapping("/global/{referralId}/{globalReferralId}")
//    @Operation(description = "Delete Global Referral from Referral")
//    public ResponseEntity<?> deleteGlobalReferral(Authentication authentication, @PathVariable Integer referralId, @PathVariable Integer globalReferralId) {
//        referralManagementService.removeGlobalReferralsFromReferral(referralId, Set.of(globalReferralId));
//        return ResponseEntity.ok().build();
//    }

    @GetMapping("/")
    @Transactional(readOnly = true)
    @Operation(description = "Get All Referrals under the company of the token owner")
    public ResponseEntity<?> getReferrals(Authentication authentication, @RequestParam(name = "limit", defaultValue = "10") Integer limit, @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(referralsRepository.findByCompany(user.getCompany(), PageRequest.of(offset, limit)));
    }

    @DeleteMapping("/{referralId}")
    @Operation(description = "Delete Referral")
    public ResponseEntity<?> deleteReferral(Authentication authentication, @PathVariable Integer referralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Referrals referral = referralsRepository.findById(referralId).orElseThrow();
        if (!referral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        referralsRepository.delete(referral);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/global")
    @Operation(description = "Create Global Referral")
    public ResponseEntity<?> createGlobalReferral(Authentication authentication, @RequestBody GlobalReferralCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Specification<GlobalReferrals> specification = GlobalReferralsSpecification.filterByCriteria(request.marketExecType(), request.referralType(), user.getCompany());

        if (globalReferralsRepository.count(specification) > 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    ErrorResponse.builder()
                            .error("ERR_DUPLICATE_GLOBAL_REFERRAL")
                            .description("A global referral with the same marketExecType and referralType already exists.")
                            .build()
            );
        }

        GlobalReferrals globalReferral = GlobalReferrals.builder()
                .company(user.getCompany())
                .marketExecType(request.marketExecType())
                .referralType(request.referralType())
                .value(request.value())
                .build();

        globalReferralsRepository.save(globalReferral);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/global")
    @Transactional(readOnly = true)
    @Operation(description = "Get Global Referrals")
    public ResponseEntity<?> getGlobalReferrals(
            Authentication authentication,
            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") Integer offset,
            @RequestParam(name = "referralType", required = false) ReferralType referralType,
            @RequestParam(name = "marketExecType", required = false) MarketExecType marketExecType
            ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<GlobalReferrals> spec = GlobalReferralsSpecification.filterByCriteria(marketExecType, referralType, user.getCompany());
        Page<GlobalReferrals> globalReferralsPage = globalReferralsRepository.findAll(spec, PageRequest.of(offset, limit));
        return ResponseEntity.ok(new PaginatedResponse<>(
                globalReferralsPage.getTotalPages(),
                globalReferralsPage.getTotalElements(),
                globalReferralsPage.getNumber(),
                globalReferralsPage.getSize(),
                globalReferralsPage.getContent().stream().map(GlobalReferralDTO::from).toList()
        ));
    }

    @PutMapping("/global/{globalReferralId}")
    @Operation(description = "Update Global Referral")
    public ResponseEntity<?> updateGlobalReferral(Authentication authentication, @RequestBody GlobalReferralCreationRequest request, @PathVariable Integer globalReferralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        GlobalReferrals globalReferral = globalReferralsRepository.findById(globalReferralId).orElseThrow();
        if (!globalReferral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }

        if (request.referralType() != null) globalReferral.setReferralType(request.referralType());
        if (request.marketExecType() != null) globalReferral.setMarketExecType(request.marketExecType());
        if (request.value() != null) globalReferral.setValue(request.value());

        globalReferralsRepository.save(globalReferral);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/global/{globalReferralId}")
    @Operation(description = "Delete Global Referral")
    public ResponseEntity<?> deleteGlobalReferral(Authentication authentication, @PathVariable Integer globalReferralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        GlobalReferrals globalReferral = globalReferralsRepository.findById(globalReferralId).orElseThrow();
        if (!globalReferral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        globalReferralsRepository.delete(globalReferral);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/self/{referralId}")
    @Operation(description = "Create Self Referral under a Referral")
    public ResponseEntity<?> createSelfReferralUnderAReferral(Authentication authentication, @RequestBody SelfReferralCreationRequest request, @PathVariable Integer referralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Referrals referral = referralsRepository.findById(referralId).orElseThrow();
        if (!referral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        if (request.departmentId() == null && request.subDepartmentId() == null && request.testId() == null) {
            return ResponseEntity.badRequest().body(ErrorResponse.builder().error("ERR_NO_VALID_ID").description("At least one of departmentId, subDepartmentId, or testId must be provided.").build());
        }
        Departments department = request.departmentId() == null ? null : departmentsRepository.findById(request.departmentId()).orElseThrow();
        Departments subDepartment = request.subDepartmentId() == null ? null : departmentsRepository.findById(request.subDepartmentId()).orElseThrow();
        Tests test = request.testId() == null ? null : testsRepository.findById(request.testId()).orElseThrow();

        SelfReferrals selfReferral = SelfReferrals.builder()
                .company(user.getCompany())
                .department(department)
                .subDepartment(subDepartment)
                .test(test)
//                .referral(referral)
                .value(request.value())
                .build();

        SelfReferrals saved = selfReferralsRepository.save(selfReferral);
        referralManagementService.addSelfReferralsToReferral(referralId, saved);

        return ResponseEntity.ok().body(SelfReferralInfoDTO.fromEntity(saved));
    }

    @PutMapping("/self/{selfReferralId}")
    @Operation(description = "Update Self Referral")
    public ResponseEntity<?> updateSelfReferral(Authentication authentication, @RequestBody SelfReferralCreationRequest request, @PathVariable Integer selfReferralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        SelfReferrals referral = selfReferralsRepository.findById(selfReferralId).orElseThrow();
        if (!referral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        Departments department = departmentsRepository.findById(request.departmentId()).orElse(null);
        Departments subDepartment = departmentsRepository.findById(request.subDepartmentId()).orElse(null);
        Tests test = testsRepository.findById(request.testId()).orElse(null);

        if (department != null) referral.setDepartment(department);
        if (subDepartment != null) referral.setSubDepartment(subDepartment);
        if (test != null) referral.setTest(test);
        if (request.value() != null) referral.setValue(request.value());

        SelfReferrals saved = selfReferralsRepository.save(referral);

        return ResponseEntity.ok().body(SelfReferralInfoDTO.fromEntity(saved));
    }

    @DeleteMapping("/self/{selfReferralId}")
    @Operation(description = "Delete Self Referral")
    public ResponseEntity<?> deleteSelfReferral(Authentication authentication, @PathVariable Integer selfReferralId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        SelfReferrals referral = selfReferralsRepository.findById(selfReferralId).orElseThrow();
        if (!referral.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        selfReferralsRepository.delete(referral);
        return ResponseEntity.ok().build();
    }
}
