package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyMasterCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.serviceimpl.JwtServiceImpl;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/master")
@RequiredArgsConstructor
@Tag(
        name = "Master Related Endpoints",
        description = "Endpoints used my admins and masters to modify masters and sub-masters"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MasterController {
    UserPassRepository userPassRepository;
    JwtServiceImpl jwtServiceImpl;
    MasterRepository masterRepository;
    CompanyUserRepository companyUserRepository;

    @PostMapping("/create/{userId}")
    @Operation(description = "Create a new master under the company of the Company Admin")
    ResponseEntity<?> createMaster(@RequestHeader("Authorization") String token, @PathVariable("userId") Integer userId) {

        String actualToken = token.replaceAll("Bearer ", "");

        Optional<UserPass> adminOpt = userPassRepository.findByUsername(jwtServiceImpl.extractName(actualToken));
        if (adminOpt.isEmpty() || !adminOpt.get().getAuthorities().contains(UserRight.COMPANY_ADMIN)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<CompanyUsers> companyUser = companyUserRepository.findById(userId);
        if (companyUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Masters master = Masters.builder()
                .companyUser(companyUser.get())
                .build();
        masterRepository.save(master);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/")
    @Operation(description = "Get all masters under the company of the company admin")
    ResponseEntity<?> getAllMasters(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Masters> results = masterRepository.findMastersByCompanyUser_Company(companyAdmin.getCompany(), PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map((x) -> CompanyUserInfoDTO.fromCompanyUser(x.getCompanyUser())).toList());

    }

    @PostMapping("/{masterId}/enable")
    @Operation(description = "Enable a master")
    ResponseEntity<?> enableMaster(@PathVariable("masterId") Integer masterId) {
        Masters master = masterRepository.findById(masterId).orElseThrow();
        master.setActive(true);
        masterRepository.save(master);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{masterId}/disable")
    @Operation(description = "Enable a master")
    ResponseEntity<?> disableMaster(@PathVariable("masterId") Integer masterId) {
        Masters master = masterRepository.findById(masterId).orElseThrow();
        master.setActive(false);
        masterRepository.save(master);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled masters under the company of the company admin")
    ResponseEntity<?> getEnabledMasters(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Masters> results = masterRepository.findMastersByCompanyUser_CompanyAndActive(companyAdmin.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map((x) -> CompanyUserInfoDTO.fromCompanyUser(x.getCompanyUser())).toList());
    }

    @GetMapping("/disabled")
    @Operation(description = "Get all enabled masters under the company of the company admin")
    ResponseEntity<?> getDisabledMasters(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Masters> results = masterRepository.findMastersByCompanyUser_CompanyAndActive(companyAdmin.getCompany(), false, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map((x) -> CompanyUserInfoDTO.fromCompanyUser(x.getCompanyUser())).toList());
    }
}