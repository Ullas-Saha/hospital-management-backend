package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.DepartmentInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.enums.DeptType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.DepartmentCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.DepartmentsRepository;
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

@RestController
@RequestMapping("/api/v1/departments/sub")
@RequiredArgsConstructor
@Tag(name = "Sub-department Management endpoints", description = "Endpoints mainly used to manage sub-department")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubDepartmentController {
    DepartmentsRepository departmentsRepository;
    CompanyUserRepository companyUserRepository;

    @Operation(description = "Create a sub-department under a department identified by it's departmentId")
    @PostMapping("/{parentDeptId}")
    ResponseEntity<?> createDepartment(Authentication authentication, @RequestBody DepartmentCreationRequest request, @PathVariable Integer parentDeptId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Departments parentDept = departmentsRepository.findById(parentDeptId).orElseThrow();

        Departments department = Departments.builder()
                .name(request.getName())
                .deptType(DeptType.SUB_DEPARTMENT)
                .parent(parentDept)
                .owner(user.getCompany())
                .build();

        departmentsRepository.save(department);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/")
    @Operation(description = "Get list of all sub-departments under the company of the logged in sub master user")
    ResponseEntity<?> getDepartment(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Departments> departments = departmentsRepository.findDepartmentsByDeptTypeAndOwner(DeptType.SUB_DEPARTMENT, user.getCompany(), PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(departments.getContent().stream().map(DepartmentInfoDTO::fromDepartments));
    }

    @DeleteMapping("/{deptId}")
    @Operation(description = "Delete a sub-department under the company of the sub-master user")
    ResponseEntity<?> deleteDepartment(@PathVariable Integer deptId) {
        Departments dept = departmentsRepository.findById(deptId).orElseThrow();
        departmentsRepository.delete(dept);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
