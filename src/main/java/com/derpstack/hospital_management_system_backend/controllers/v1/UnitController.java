package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.UnitInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.UnitCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.UnitsRepository;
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
@RequestMapping("/api/v1/units")
@RequiredArgsConstructor
@Tag(
        name = "Unit Related Endpoints",
        description = "Endpoints used by masters to create, delete and get units"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class UnitController {
    UnitsRepository unitsRepository;
    private final CompanyUserRepository companyUserRepository;

    @GetMapping("/")
    @Operation(description = "Get All Units under the company of the token owner")
    ResponseEntity<?> getUnits(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Units> units = unitsRepository.findByCompany(user.getCompany(), PageRequest.of(offset, limit));
        return ResponseEntity.ok(units.getContent().stream().map(UnitInfoDTO::fromUnits).toList());
    }

    @PostMapping("/")
    @Operation(description = "Create Units under the company of the token owner")
    ResponseEntity<?> createUnit(Authentication authentication, @RequestBody UnitCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Units machine = Units.builder()
                .name(request.getName())
                .company(user.getCompany())
                .active(true)
                .build();

        unitsRepository.save(machine);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Delete a signature identified by it's signature ID")
    @DeleteMapping("/{unitId}")
    ResponseEntity<?> deleteUnit(@PathVariable Integer unitId) {
        Optional<Units> unitsOptional = unitsRepository.findById(unitId);
        if (unitsOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        unitsRepository.delete(unitsOptional.get());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{unitId}/enable")
    @Operation(description = "Enable a unit if the unit is under the company of the master")
    ResponseEntity<?> enableUnit(@PathVariable Integer unitId) {
        Units unit = unitsRepository.findById(unitId).orElseThrow();
        unit.setActive(true);
        unitsRepository.save(unit);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{machinesId}/disable")
    @Operation(description = "Disable a unit if the unit is under the company of the master")
    ResponseEntity<?> disableUnit(@PathVariable Integer machinesId) {
        Units unit = unitsRepository.findById(machinesId).orElseThrow();
        unit.setActive(false);
        unitsRepository.save(unit);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled units under the company of the master")
    ResponseEntity<?> getDisabledUnits(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Units> results = unitsRepository.findByCompanyAndActive(companyAdmin.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map(UnitInfoDTO::fromUnits).toList());
    }
}
