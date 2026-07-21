package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import com.derpstack.hospital_management_system_backend.mappers.CompanyUsersMapper;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.UserPagePermissionsUpdateRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.UserPermissionsUpdateRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.specifications.CompanyUserSpecification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/company")
@RequiredArgsConstructor
@Tag(name = "Company Admin Endpoints", description = "Endpoints mainly used by company admins")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CompanyAdminController {
    CompanyUserRepository companyUserRepository;
    UserPassRepository userPassRepository;
    CompanyUsersMapper companyUsersMapper;
    PasswordEncoder passwordEncoder;

    @PostMapping("/users")
    @Operation(description = "register a new company admin user")
    ResponseEntity<?> registerUser(Authentication authentication, @RequestBody CompanyUserCreationRequest request) {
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
                .rights(request.getUserRights() == null ? new ArrayList<>() : request.getUserRights())
                .usertype(UserType.COMPANY_USER)
                .build();

        CompanyUsers companyUser = CompanyUsers.builder()
                .company(companyAdmin.getCompany())
                .userPass(user)
                .phone(request.getPhone())
                .address(request.getAddress())
                .active(true)
                .code(request.getCode())
                .gender(request.getGender())
                .name(request.getName())
                .allowedPages(request.getAllowedPages())
                .permissions(request.getPermissions())
                .build();

        companyUserRepository.save(companyUser);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/users")
    @Operation(description = "Get all Users under the company of the company admin")
    ResponseEntity<?> getAllUsers(Authentication authentication, @RequestParam(required = false) Boolean active, @RequestParam(required = false) String search, @RequestParam(name = "limit", required = false, defaultValue = "10") Integer limit, @RequestParam(name = "offset", required = false, defaultValue = "0") Integer offset) {

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Specification<CompanyUsers> spec = CompanyUserSpecification.filterByCriteria(search, companyAdmin.getCompany().getId(), active);

        Page<CompanyUsers> companyUsersPage = companyUserRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("name").ascending()));

        return ResponseEntity.ok(new PaginatedResponse<>(
                companyUsersPage.getTotalPages(),
                companyUsersPage.getTotalElements(),
                companyUsersPage.getNumber(),
                companyUsersPage.getSize(),
                companyUsersPage.getContent().stream().map(CompanyUserInfoDTO::fromCompanyUser).toList()
        ));
    }

    @GetMapping("/users/{userId}")
    @Operation(description = "Get a single user by user id")
    ResponseEntity<?> getUserById(@PathVariable("userId") Integer userId) {
        Optional<CompanyUsers> user = companyUserRepository.findById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(CompanyUserInfoDTO.fromCompanyUser(user.get()));
    }

    @DeleteMapping("/users/{userId}")
    @Operation(description = "delete a single user identified by it's user id. This works only if the user is under the company admins company")
    ResponseEntity<?> deleteUser(@PathVariable("userId") Integer userId) {
        Optional<CompanyUsers> user = companyUserRepository.findById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        companyUserRepository.delete(user.get());
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/users/{userId}")
    ResponseEntity<?> updateUser(@PathVariable("userId") Integer userId, @RequestBody CompanyUserCreationRequest request) {
        CompanyUsers user = companyUserRepository.findById(userId).orElseThrow();
        UserPass oldUserPass = user.getUserPass();

        if (request.getUsername() != null && !oldUserPass.getUsername().equals(request.getUsername()) && userPassRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        if (request.getEmail() != null && !oldUserPass.getEmail().equals(request.getEmail()) && userPassRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        if (request.getCode() !=null) user.setCode(request.getCode());
        if (request.getName() != null) user.setName(request.getName());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getUsername() != null) oldUserPass.setUsername(request.getUsername());
        if (request.getEmail() != null) oldUserPass.setEmail(request.getEmail());
        if (request.getPassword() != null) oldUserPass.setPassword(passwordEncoder.encode(request.getPassword()));
        if (request.getRole() != null) user.setRole(request.getRole());
        if (request.getModules() != null) oldUserPass.setModules(request.getModules());
        if (request.getUserRights() != null) oldUserPass.setRights(request.getUserRights());
        if (request.getAllowedPages() != null) user.setAllowedPages(request.getAllowedPages());
        if (request.getPermissions() != null) user.setPermissions(request.getPermissions());

        userPassRepository.save(oldUserPass);
        CompanyUsers updatedUser = companyUsersMapper.fromCompanyUserCreationRequest(request);
        companyUsersMapper.updateCompanyUsers(user, updatedUser);
        companyUserRepository.save(user);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/")
    ResponseEntity<?> getCompanyDetails(Authentication authentication) {
        CompanyUsers admin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(admin.getCompany());
    }

    @PostMapping("/users/{userId}/enable")
    ResponseEntity<?> enableUserActiveStatus(@PathVariable("userId") Integer userId) {
        CompanyUsers user = companyUserRepository.findById(userId).orElseThrow();
        user.setActive(true);
        companyUserRepository.save(user);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(user.getActive()).build());
    }

    @PostMapping("/users/{userId}/disable")
    ResponseEntity<?> disableUserActiveStatus(@PathVariable("userId") Integer userId) {
        CompanyUsers user = companyUserRepository.findById(userId).orElseThrow();
        user.setActive(true);
        companyUserRepository.save(user);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(user.getActive()).build());
    }

    @GetMapping("/users/enabled")
    ResponseEntity<?> getEnabledUsers(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<CompanyUsers> companyUsersPage = companyUserRepository.findCompanyUsersByCompanyAndActive(companyAdmin.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(companyUsersPage.getContent().stream().map(CompanyUserInfoDTO::fromCompanyUser).toList());
    }

    @GetMapping("/users/disabled")
    ResponseEntity<?> getDisabledUsers(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<CompanyUsers> companyUsersPage = companyUserRepository.findCompanyUsersByCompanyAndActive(companyAdmin.getCompany(), false, PageRequest.of(offset, limit));

        return ResponseEntity.ok(companyUsersPage.getContent().stream().map(CompanyUserInfoDTO::fromCompanyUser).toList());
    }

    @PutMapping("/users/permissions")
    ResponseEntity<?> setUserPermissions(Authentication authentication, @RequestBody UserPermissionsUpdateRequest permissions) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        CompanyUsers user = companyUserRepository.findById(permissions.getUserId()).orElseThrow();

        if (!companyAdmin.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        user.setPermissions(permissions.getPermissions());

        companyUserRepository.save(user);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/users/page/permissions")
    ResponseEntity<?> setUserPagePermissions(Authentication authentication, @RequestBody UserPagePermissionsUpdateRequest permissions) {
        CompanyUsers companyAdmin = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        CompanyUsers user = companyUserRepository.findById(permissions.getUserId()).orElseThrow();

        if (!companyAdmin.getCompany().equals(user.getCompany())) {
            return ResponseEntity.badRequest().build();
        }
        user.setAllowedPages(permissions.getAllowedPages());

        companyUserRepository.save(user);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}