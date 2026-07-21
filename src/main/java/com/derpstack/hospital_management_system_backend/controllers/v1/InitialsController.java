package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.InitialInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Initials;
import com.derpstack.hospital_management_system_backend.models.requestmodels.InitialCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.InitialsRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;

@RestController
@RequestMapping("/api/v1/initials")
@Tag(
        name = "Initials Endpoint",
        description = "Simple endpoint used to manage company initials"
)
public class InitialsController {

    CompanyUserRepository companyUserRepository;
    InitialsRepository initialsRepository;

    public InitialsController(CompanyUserRepository companyUserRepository, InitialsRepository initialsRepository) {
        this.companyUserRepository = companyUserRepository;
        this.initialsRepository = initialsRepository;
    }

    @PostMapping("/")
    ResponseEntity<?> createInitial(Authentication authentication, @RequestBody InitialCreationRequest request) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Initials initial = Initials.builder()
                .company(companies)
                .initial(request.getInitial())
                .gender(request.getGender())
                .active(true)
                .build();
        initialsRepository.save(initial);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/")
    ResponseEntity<?> getInitials(Authentication authentication, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "0") Integer offset) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        return ResponseEntity.ok(initialsRepository.findByCompany(companies, PageRequest.of(offset, limit, Sort.by("id").ascending())).getContent().stream().map(InitialInfoDTO::fromEntity));
    }

    @DeleteMapping("/{initialId}")
    ResponseEntity<?> deleteInitial(Authentication authentication, @PathVariable Integer initialId) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Initials initial = initialsRepository.findById(initialId).orElseThrow();
        if (!(initial.getCompany() == companies)) {
            return ResponseEntity.badRequest().build();
        }
        initialsRepository.delete(initial);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{initialId}")
    ResponseEntity<?> updateInitial(Authentication authentication, @PathVariable Integer initialId, @RequestBody InitialCreationRequest request) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Initials initial = initialsRepository.findById(initialId).orElseThrow();
        if (!(initial.getCompany() == companies)) {
            return ResponseEntity.badRequest().build();
        }
        initial.setInitial(request.getInitial());
        initial.setGender(request.getGender());
        initialsRepository.save(initial);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/enable")
    ResponseEntity<?> enableInitial(Authentication authentication, @PathVariable Integer id) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Initials initial = initialsRepository.findById(id).orElseThrow();
        if (!(initial.getCompany() == companies)) {
            return ResponseEntity.badRequest().build();
        }
        initial.setActive(true);
        initialsRepository.save(initial);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/disable")
    ResponseEntity<?> disableInitial(Authentication authentication, @PathVariable Integer id) {
        Companies companies = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Initials initial = initialsRepository.findById(id).orElseThrow();
        if (!(initial.getCompany() == companies)) {
            return ResponseEntity.badRequest().build();
        }
        initial.setActive(false);
        initialsRepository.save(initial);
        return ResponseEntity.ok().build();
    }
}
