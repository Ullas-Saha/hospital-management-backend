package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.DepartmentInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.enums.DeptType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DepartmentCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DepartmentUpdateRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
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
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "Department related endpoints", description = "Endpoints used to manage departments")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
// owned by: CompanySubMaster
public class DepartmentController {
    DepartmentsRepository departmentsRepository;
    CompanyUserRepository companyUserRepository;

    @PostMapping("/")
    @Operation(description = "Create a new Department under the Sub-master's company")
    ResponseEntity<?> createDepartment(Authentication authentication, @RequestBody DepartmentCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Departments department = Departments.builder()
                .name(request.getName())
                .deptType(DeptType.DEPARTMENT)
                .owner(user.getCompany())
                .active(true)
                .build();

        departmentsRepository.save(department);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @PutMapping("/{departmentId}")
    @Operation(description = "Update a department's name or id")
    ResponseEntity<?> updateDepartment(@PathVariable Integer departmentId, @RequestBody DepartmentUpdateRequest request) {
        Departments department = departmentsRepository.findById(departmentId).orElseThrow();
        if (request.getName() != null) {
            department.setName(request.getName());
        }

        if (request.getParentDeptId() != null) {
            Departments parent = departmentsRepository.findById(request.getParentDeptId()).orElseThrow();
            department.setParent(parent);
        }

        departmentsRepository.save(department);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @GetMapping("/")
    @Operation(description = "Get sub-masters under the company of the sub-master")
    ResponseEntity<?> getDepartment(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Departments> departments = departmentsRepository.findDepartmentsByDeptTypeAndOwner(DeptType.DEPARTMENT, user.getCompany(), PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(departments.getContent().stream().map(DepartmentInfoDTO::fromDepartments));
    }

    @DeleteMapping("/{deptId}")
    @Operation(description = "Delete a department if the department is under the company of the sub-master")
    ResponseEntity<?> deleteDepartment(@PathVariable Integer deptId) {
        Departments deptOpt = departmentsRepository.findById(deptId).orElseThrow();
        departmentsRepository.delete(deptOpt);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{deptId}/enable")
    @Operation(description = "Enable a department if the department is under the company of the sub-master")
    ResponseEntity<?> enableDepartment(@PathVariable Integer deptId) {
        Departments deptOpt = departmentsRepository.findById(deptId).orElseThrow();
        deptOpt.setActive(true);
        departmentsRepository.save(deptOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{deptId}/disable")
    @Operation(description = "Disable a department if the department is under the company of the sub-master")
    ResponseEntity<?> disableDepartment(@PathVariable Integer deptId) {
        Departments deptOpt = departmentsRepository.findById(deptId).orElseThrow();
        deptOpt.setActive(false);
        departmentsRepository.save(deptOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled departments under the company of the sub-master")
    ResponseEntity<?> getEnabledDepartments(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Departments> departments = departmentsRepository.findDepartmentsByDeptTypeAndOwnerAndActive(DeptType.DEPARTMENT, user.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(departments.getContent().stream().map(DepartmentInfoDTO::fromDepartments));
    }

    @GetMapping("/disabled")
    @Operation(description = "Get all enabled departments under the company of the sub-master")
    ResponseEntity<?> getDisabledDepartments(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Page<Departments> departments = departmentsRepository.findDepartmentsByDeptTypeAndOwnerAndActive(DeptType.DEPARTMENT, user.getCompany(), false, PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(departments.getContent().stream().map(DepartmentInfoDTO::fromDepartments));
    }
}
