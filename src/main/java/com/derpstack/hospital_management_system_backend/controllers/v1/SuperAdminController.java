package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import com.derpstack.hospital_management_system_backend.mappers.CompanyAdminMapper;
import com.derpstack.hospital_management_system_backend.mappers.CompanyMapper;
import com.derpstack.hospital_management_system_backend.mappers.CompanyUsersMapper;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyAdminCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyRegistrationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserUpdateRequestForSuperAdmin;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.JwtService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/super/admin/")
@Tag(
        name = "Super Admin Endpoint",
        description = "Super Admin related endpoints mainly used to manage and register companies"
)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SuperAdminController {
    CompanyMapper companyMapper;
    CompanyRepository companyRepository;
    PasswordEncoder passwordEncoder;
    UserPassRepository userPassRepository;
    CompanyUserRepository companyUserRepository;


    @Operation(description = "Register a new company")
    @PostMapping("/companies/register")
    public ResponseEntity<?> registerCompany(@RequestBody CompanyRegistrationRequest request) {
        if (request.getActive() == null) {
            request.setActive(true);
        }

        Companies company = CompanyMapper.fromCompanyCreationRequest(request);
        companyRepository.save(company);
        String id;
        if (company.getId() < 10) {
            id = "00" + company.getId();
        } else if (company.getId() < 100) {
            id = "0" + company.getId();
        } else {
            id = String.valueOf(company.getId());
        }
        company.setCode("P" + id);
        companyRepository.save(company);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Get all the companies")
    @GetMapping("/companies")
    public ResponseEntity<?> getAllCompanies(@Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Page<Companies> limitCompanies = companyRepository.findAll(PageRequest.of(offset, limit));
        return ResponseEntity.ok(limitCompanies.getContent());
    }

    @Operation(summary = "Delete a company", description = "Delete a company by it's company code")
    @DeleteMapping("/companies/{companyId}")
    public ResponseEntity<?> deleteCompany(@PathVariable("companyId") Integer companyId) {
        companyRepository.deleteById(companyId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(description = "Create an admin for a company")
    @PostMapping("/companies/admin")
    ResponseEntity<?> registerAdmin(@RequestBody CompanyAdminCreationRequest request) {
        if (!companyRepository.existsByCode(request.getCompanyCode())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.builder().error("ERR_NO_COMPANY").description("No such company exists"));
        }

        if (companyUserRepository.existsByUserPass_Username(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Optional<Companies> companyOpt = companyRepository.findByCode(request.getCompanyCode());
        if (companyOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        CompanyUsers newCompanyAdmin = CompanyUsers.builder()
                .company(companyOpt.get())
                .phone(request.getPhone())
                .gender(request.getGender())
                .name(request.getName())
                .address(request.getAddress())
                .userPass(
                        UserPass.builder()
                                .email(request.getEmail())
                                .username(request.getUsername())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .modules(companyOpt.get().getModulesAllowed())
                                .rights(List.of(UserRight.COMPANY_ADMIN))
                                .usertype(UserType.COMPANY_ADMIN)
                                .build()
                )
                .build();

        companyUserRepository.save(newCompanyAdmin);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{adminId}")
    ResponseEntity<?> deleteAdmin(@PathVariable int adminId) {

        if (!companyUserRepository.existsById(adminId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        companyUserRepository.deleteById(adminId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/{companyId}/admin")
    ResponseEntity<?> getAdmin(@PathVariable int companyId, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        if (!companyRepository.existsById(companyId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Companies company = companyRepository.findById(companyId).orElseThrow();
        Page<CompanyUsers> pageableAdminList = companyUserRepository.findCompanyUsersByCompany(company,PageRequest.of(offset, limit));

//        return ResponseEntity.status(HttpStatus.OK).body(pageableAdminList.getContent().stream().filter((x) -> x.getUserPass().getRights().contains(UserRight.COMPANY_ADMIN)).toList());
        return ResponseEntity.status(HttpStatus.OK).body(pageableAdminList.getContent());
    }

    @PutMapping("/{companyId}/active")
    ResponseEntity<?> makeCompanyActive(@PathVariable int companyId) {

        Optional<Companies> companyOpt = companyRepository.findById(companyId);

        if (companyOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Companies company = companyOpt.get();

        company.setActive(true);
        companyRepository.save(company);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/{companyId}/inactive")
    ResponseEntity<?> makeCompanyInactive(@PathVariable int companyId) {
        Optional<Companies> companyOpt = companyRepository.findById(companyId);

        if (companyOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Companies company = companyOpt.get();

        company.setActive(false);
        companyRepository.save(company);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/{companyId}")
    ResponseEntity<?> updateCompany(@PathVariable int companyId, @RequestBody CompanyRegistrationRequest request) {
        Optional<Companies> companyOpt = companyRepository.findById(companyId);

        if (companyOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Companies oldCompany = companyOpt.get();

        companyMapper.updateCompany(oldCompany, CompanyMapper.fromCompanyCreationRequest(request));
        companyRepository.save(oldCompany);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("company/users")
    ResponseEntity<?> getAllUsers(@Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Page<CompanyUsers> companyUsersPage = companyUserRepository.findAll(PageRequest.of(offset, limit));

        return ResponseEntity.ok(companyUsersPage.getContent().stream().map(CompanyUserInfoDTO::fromCompanyUser).toList());
    }

    @PutMapping("company/users/{userId}")
    ResponseEntity<?> updateUser(CompanyUserUpdateRequestForSuperAdmin request, @PathVariable int userId) {
        CompanyUsers user = companyUserRepository.findById(userId).orElseThrow();

        UserPass updateUserPass = UserPass.updateFromCompanyUserUpdateRequestForSuperAdmin(user.getUserPass(), request);
        userPassRepository.save(updateUserPass);

        Companies company = companyRepository.findByCode(request.getCompanyCode()).orElseThrow();

        CompanyUsers updatedCompanyUser = CompanyUsers.updateFromCompanyUserUpdateRequestForSuperAdmin(user, request, company, updateUserPass);
        companyUserRepository.save(updatedCompanyUser);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
