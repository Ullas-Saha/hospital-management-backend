package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.MachineInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.MachineCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.MachinesRepository;
import com.derpstack.hospital_management_system_backend.repositories.MasterRepository;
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
@RequestMapping("/api/v1/machines")
@RequiredArgsConstructor
@Tag(
        name = "Machines Related Endpoints",
        description = "Endpoints used by masters to create, delete and get machines"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
// owned by: Master
public class MachineController {
    MachinesRepository machinesRepository;
    CompanyUserRepository companyUserRepository;

    @GetMapping("/")
    @Operation(description = "Get All Machines under the company of the token owner")
    ResponseEntity<?> getMachines(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Machines> machines = machinesRepository.findByCompany(user.getCompany(), PageRequest.of(offset, limit));
        return ResponseEntity.ok(machines.getContent().stream().map(MachineInfoDTO::fromMachines).toList());
    }

    @PostMapping("/")
    @Operation(description = "Create Machines under the company of the token owner")
    ResponseEntity<?> createMachine(Authentication authentication, @RequestBody MachineCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Machines machine = Machines.builder()
                .name(request.getName())
                .code(request.getCode())
                .active(true)
                .company(user.getCompany())
                .build();

        machinesRepository.save(machine);
        return ResponseEntity.ok().build();
    }

    @Operation(description = "Delete a machine identified by it's machine ID")
    @DeleteMapping("/{machinesId}")
    ResponseEntity<?> deleteMachine(@PathVariable Integer machinesId) {
        Optional<Machines> machinesOptional = machinesRepository.findById(machinesId);
        if (machinesOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        machinesRepository.delete(machinesOptional.get());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{machinesId}/enable")
    @Operation(description = "Enable a machine if the machine is under the company of the master")
    ResponseEntity<?> enableMachine(@PathVariable Integer machinesId) {
        Machines machinesOpt = machinesRepository.findById(machinesId).orElseThrow();
        machinesOpt.setActive(true);
        machinesRepository.save(machinesOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{machinesId}/disable")
    @Operation(description = "Disable a machine if the machine is under the company of the master")
    ResponseEntity<?> disableMachine(@PathVariable Integer machinesId) {
        Machines machinesOpt = machinesRepository.findById(machinesId).orElseThrow();
        machinesOpt.setActive(false);
        machinesRepository.save(machinesOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled machines under the company of the master")
    ResponseEntity<?> getEnabledMachines(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Machines> results = machinesRepository.findByCompanyAndActive(user.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map(MachineInfoDTO::fromMachines).toList());
    }
}
