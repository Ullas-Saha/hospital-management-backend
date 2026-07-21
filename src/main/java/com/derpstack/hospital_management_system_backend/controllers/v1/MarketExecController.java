package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.MarketExecDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.MarketExec;
import com.derpstack.hospital_management_system_backend.models.requestmodels.MarketExecCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.MarketExecRepository;
import com.derpstack.hospital_management_system_backend.specifications.MarketExecSpecification;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/marketexec")
@RequiredArgsConstructor
@Tag(
        name = "Market Executive Related Endpoints",
        description = "Endpoints used to create, delete and get Market Executives"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MarketExecController {
    CompanyUserRepository companyUserRepository;
    MarketExecRepository marketExecRepository;

    @PostMapping("/")
    public ResponseEntity<?> createMarketExec(Authentication authentication, @RequestBody MarketExecCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        MarketExec exec = MarketExec.builder()
                .company(user.getCompany())
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .build();

        marketExecRepository.save(exec);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/")
    public ResponseEntity<?> getMarketExecs(
            Authentication authentication,
            @RequestParam(value = "limit", defaultValue = "10") Integer limit,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "address", required = false) String address
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<MarketExec> spec = MarketExecSpecification.filterByCriteria(name, phone, email, address, user.getCompany());
        Page<MarketExec> execs = marketExecRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("id").ascending()));
        return ResponseEntity.ok(
                new PaginatedResponse<>(
                        execs.getTotalPages(),
                        execs.getTotalElements(),
                        execs.getNumber(),
                        execs.getSize(),
                        execs.getContent().stream().map(MarketExecDTO::from).toList()
                )
        );
    }

    @DeleteMapping("/{execId}")
    public ResponseEntity<?> deleteMarketExec(Authentication authentication, @PathVariable("execId") Integer execId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        MarketExec exec = marketExecRepository.findById(execId).orElseThrow();

        if (!(exec.getCompany().getId() == user.getCompany().getId())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        marketExecRepository.delete(exec);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/{execId}")
    public ResponseEntity<?> updateMarketExec(Authentication authentication, @PathVariable("execId") Integer execId, @RequestBody MarketExecCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        MarketExec exec = marketExecRepository.findById(execId).orElseThrow();

        if (!exec.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (request.getName() != null) exec.setName(request.getName());
        if (request.getEmail() != null) exec.setEmail(request.getEmail());
        if (request.getPhone() != null) exec.setPhone(request.getPhone());
        if (request.getAddress() != null) exec.setAddress(request.getAddress());

        marketExecRepository.save(exec);

        return ResponseEntity.ok().build();
    }
}
