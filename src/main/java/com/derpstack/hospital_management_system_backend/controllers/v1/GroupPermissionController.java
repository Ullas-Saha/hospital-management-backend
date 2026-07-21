package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.PermissionGroupInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.models.requestmodels.PermissionGroupCreationRequest;
import com.derpstack.hospital_management_system_backend.entities.PermissionGroups;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.PermissionGroupRepository;
import com.derpstack.hospital_management_system_backend.specifications.PermissionGroupsSpecification;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/group")
@RequiredArgsConstructor
@Tag(name = "Group Permission Endpoints", description = "Endpoints mainly used to manage user groups and their permissions")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupPermissionController {

    private final PermissionGroupRepository permissionGroupRepository;
    private final CompanyUserRepository companyUserRepository;

    @PostMapping("/")
    ResponseEntity<?> createGroup(@RequestBody PermissionGroupCreationRequest request, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        PermissionGroups permissionGroups = PermissionGroups.builder()
                .name(request.name())
                .company(companyUser.getCompany())
                .permissions(request.permissions())
                .modules(request.modules())
                .allowedPages(request.allowedPages())
                .build();

        return ResponseEntity.ok(PermissionGroupInfoDTO.from(permissionGroupRepository.save(permissionGroups)));
    }

    @PostMapping("/{groupId}/{userId}")
    ResponseEntity<?> addUserToGroup(@PathVariable Integer groupId, @PathVariable Integer userId, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        PermissionGroups permissionGroup = permissionGroupRepository.findByIdAndCompany(groupId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Permission group not found"));

        CompanyUsers userToAdd = companyUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        permissionGroup.getUsers().add(userToAdd);
        userToAdd.getPermissionGroups().add(permissionGroup);

        permissionGroupRepository.save(permissionGroup);
        companyUserRepository.save(companyUser);

        return ResponseEntity.ok(PermissionGroupInfoDTO.from(permissionGroup));
    }

    @DeleteMapping("/{groupId}/{userId}")
    ResponseEntity<?> removeUserFromGroup(@PathVariable Integer groupId,@PathVariable Integer userId, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        PermissionGroups permissionGroup = permissionGroupRepository.findByIdAndCompany(groupId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Permission group not found"));

        CompanyUsers userToRemove = companyUserRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        permissionGroup.getUsers().remove(userToRemove);
        userToRemove.getPermissionGroups().remove(permissionGroup);

        permissionGroupRepository.save(permissionGroup);
        companyUserRepository.save(companyUser);

        return ResponseEntity.ok(PermissionGroupInfoDTO.from(permissionGroup));
    }

    @GetMapping("/{groupId}")
    ResponseEntity<?> getGroupDetails(@PathVariable Integer groupId, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        PermissionGroups permissionGroup = permissionGroupRepository.findByIdAndCompany(groupId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Permission group not found"));

        return ResponseEntity.ok(PermissionGroupInfoDTO.from(permissionGroup));
    }

    @GetMapping("/{groupId}/users")
    ResponseEntity<?> getAllGroups(Authentication authentication, @PathVariable Integer groupId) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        PermissionGroups permissionGroup = permissionGroupRepository.findByIdAndCompany(groupId, companyUser.getCompany()).orElseThrow();

        return ResponseEntity.ok(permissionGroup.getUsers().stream().map(CompanyUserMinimalInfoDTO::fromCompanyUsers).toList());
    }

    @GetMapping("/")
    ResponseEntity<?> getAllGroups(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Integer> excludeIds,
            @RequestParam(required = false) List<Integer> userIds,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset
    ) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Specification<PermissionGroups> spec = PermissionGroupsSpecification.filterByCriteria(
                search,
                companyUser.getCompany().getId(),
                excludeIds,
                userIds
        );
        Page<PermissionGroups> page = permissionGroupRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("name")));
        return ResponseEntity.ok(new PaginatedResponse<>(page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getContent().stream()
                        .map(PermissionGroupInfoDTO::from)
                        .toList()));
    }

    @PostMapping("/{groupId}")
    ResponseEntity<?> updateGroup(
            @PathVariable Integer groupId,
            @RequestBody PermissionGroupCreationRequest request,
            Authentication authentication
    ) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        PermissionGroups permissionGroup = permissionGroupRepository.findByIdAndCompany(groupId, companyUser.getCompany())
                .orElseThrow(() -> new RuntimeException("Permission group not found"));

        permissionGroup.setName(request.name());
        permissionGroup.setPermissions(request.permissions());
        permissionGroup.setModules(request.modules());
        permissionGroup.setAllowedPages(request.allowedPages());

        return ResponseEntity.ok(PermissionGroupInfoDTO.from(permissionGroupRepository.save(permissionGroup)));
    }
}
