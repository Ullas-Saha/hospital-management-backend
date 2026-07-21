package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.CompanyUserMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Phlebotomists;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.PhlebotomistsRepository;
import com.derpstack.hospital_management_system_backend.repositories.UserPassRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/phlebotomists")
@RequiredArgsConstructor
@Tag(
        name = "Reception Related Endpoints",
        description = "Endpoints used to create, delete and get patient sample records"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PhlebotomistsController {
    CompanyUserRepository companyUserRepository;
    UserPassRepository userPassRepository;
    PasswordEncoder passwordEncoder;
    PhlebotomistsRepository phlebotomistsRepository;

    @PostMapping("/")
    public ResponseEntity<?> createPhlebotomist(Authentication authentication,@RequestBody CompanyUserCreationRequest request) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        request.setCode(companyAdmin.getCompany().getCode());

        if (userPassRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        if (userPassRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        UserPass user = UserPass.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .username(request.getUsername())
                .modules(request.getModules())
                .build();

        CompanyUsers companyUser = CompanyUsers.builder()
                .company(companyAdmin.getCompany())
                .userPass(user)
                .phone(request.getPhone())
                .address(request.getAddress())
                .code(request.getCode())
                .gender(request.getGender())
                .name(request.getName())
                .build();

        CompanyUsers savedUser = companyUserRepository.save(companyUser);

        Phlebotomists phlebotomist = Phlebotomists.builder().companyUser(savedUser).build();
        phlebotomistsRepository.save(phlebotomist);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/")
    public ResponseEntity<?> getPhlebotomists(Authentication authentication, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(defaultValue = "0") Integer offset) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(phlebotomistsRepository.findByCompanyUser_Company(companyAdmin.getCompany(), PageRequest.of(offset, limit, Sort.by("id").ascending())).getContent().stream().map(x -> CompanyUserMinimalInfoDTO.builder().id(x.getId()).email(x.getCompanyUser().getUserPass().getEmail()).name(x.getCompanyUser().getName()).build()));
    }

    //update name gender phone email address of the phlebotomist
    @PutMapping("/{phlebotomistId}")
    public ResponseEntity<?> updatePhlebotomist(Authentication authentication, @PathVariable Integer phlebotomistId, @RequestBody CompanyUserCreationRequest request) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Phlebotomists phlebotomist = phlebotomistsRepository.findById(phlebotomistId).orElseThrow();
        if (!(phlebotomist.getCompanyUser().getCompany() == companyAdmin.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        CompanyUsers companyUser = phlebotomist.getCompanyUser();
        companyUser.setName(request.getName());
        companyUser.setGender(request.getGender());
        companyUser.setPhone(request.getPhone());
        companyUser.setAddress(request.getAddress());
        companyUser.getUserPass().setEmail(request.getEmail());
        companyUserRepository.save(companyUser);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{phlebotomistId}")
    public ResponseEntity<?> deletePhlebotomist(Authentication authentication, @PathVariable Integer phlebotomistId) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Phlebotomists phlebotomist = phlebotomistsRepository.findById(phlebotomistId).orElseThrow();
        if (!(phlebotomist.getCompanyUser().getCompany() == companyAdmin.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        phlebotomistsRepository.delete(phlebotomist);
        companyUserRepository.delete(phlebotomist.getCompanyUser());
        return ResponseEntity.ok().build();
    }
}
