package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.ParameterInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.ParameterRangeDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.helper.ParameterTreeBuilder;
import com.derpstack.hospital_management_system_backend.models.requestmodels.ParameterChildCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.ParameterCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.ParameterRangeCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.TestChildCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.specifications.ParametersSpecification;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/parameters")
@RequiredArgsConstructor
@Tag(
        name = "Parameters Related Endpoints",
        description = "Endpoints used to create, delete and get parameters"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParameterController {
    CompanyUserRepository companyUserRepository;
    ParameterRepository parameterRepository;
    DepartmentsRepository departmentsRepository;
    ParameterChildrenRepository parameterChildrenRepository;
    ParameterTreeBuilder parameterTreeBuilder;
    ParameterRangesRepository parameterRangesRepository;

    @GetMapping("/")
    ResponseEntity<?> getParameters(
            Authentication authentication,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "true") Boolean active,
            @RequestParam(required = false) Integer subDepartment,
            @RequestParam(required = false) List<Integer> excludeIds,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset
            ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Specification<Parameters> spec = ParametersSpecification.filterByCriteria(search, active, user.getCompany().getId(), subDepartment, excludeIds);
        Page<Parameters> parameters = parameterRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("parameterName").ascending()));

        return ResponseEntity.ok(new PaginatedResponse<>(parameters.getTotalPages(), parameters.getTotalElements(), parameters.getNumber(), parameters.getSize(), parameters.getContent().stream().map(ParameterInfoDTO::fromParameter).toList()));
    }

    @GetMapping("/children/{parameterId}")
    ResponseEntity<?> getChildrenUnderParameter(@PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        List<ParameterChildren> children = parameterChildrenRepository.findParameterChildrenByParent(parameter);

        return ResponseEntity.ok(children.stream().map(x -> ParameterInfoDTO.fromParameter(x.getChild())).toList());
    }

    @GetMapping("/childTree/{deptId}")
    @Operation(description = "Get a tree of all parameters and sub-tests")
    ResponseEntity<?> getTestTree(@PathVariable Integer deptId) {
        List<ParameterChildren> tests = parameterChildrenRepository.findTopMostParametersByDepartmentId(deptId);
        return ResponseEntity.status(HttpStatus.OK).body(tests.stream().map(x -> parameterTreeBuilder.buildTreeForSingleParameter(x.getParent(), x)).toList());
    }

    @GetMapping("/childTree/{deptId}/{parameterId}")
    @Operation(description = "Get a tree of all tests and sub-tests")
    ResponseEntity<?> getTestTree(@PathVariable Integer deptId, @PathVariable Integer parameterId) {
        List<ParameterChildren> tests = parameterChildrenRepository.findTopMostParametersByDepartmentIdAndParameterId(deptId, parameterId);
        return ResponseEntity.status(HttpStatus.OK).body(tests.stream().map(x -> parameterTreeBuilder.buildTreeForSingleParameter(x.getParent(), x)).toList());
    }

    @GetMapping("/{deptId}")
    ResponseEntity<?> getParametersByDepartment(@PathVariable Integer deptId) {
        Departments subDepartment = departmentsRepository.findById(deptId).orElseThrow();
        List<Parameters> parameters = parameterRepository.findBySubDepartment_Id(subDepartment.getId());
        return ResponseEntity.ok(parameters.stream().map(ParameterInfoDTO::fromParameter).toList());
    }

    @PostMapping("/{deptId}")
    ResponseEntity<?> createParameter(Authentication authentication, @RequestBody ParameterCreationRequest request, @PathVariable Integer deptId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Departments subDepartment = departmentsRepository.findById(deptId).orElseThrow();
        if (parameterRepository.existsByParameterName(request.getParameterName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Parameters parameter = Parameters.builder()
                .subDepartment(subDepartment)
                .company(user.getCompany())
                .parameterName(request.getParameterName())
                .reportDisplayName(request.getReportDisplayName())
                .serviceType(request.getServiceType())
                .method(request.getMethod())
                .details(request.getDetails())
                .active(true)
                .build();

        parameterRepository.save(parameter);

        return ResponseEntity.ok().build();
    }

    @Operation(description = "Set a test as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/add")
    ResponseEntity<?> createSubParameter(@RequestBody ParameterChildCreationRequest request) {
        Parameters parentTest = parameterRepository.findById(request.getParentId()).orElseThrow();

        Parameters childTest = parameterRepository.findById(request.getChildId()).orElseThrow();

        if (parentTest.getSubDepartment() != childTest.getSubDepartment()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        ParameterChildren child = ParameterChildren.builder()
                .parent(parentTest)
                .serialNumber(request.getSerialNumber())
                .child(childTest)
                .build();

        parameterChildrenRepository.save(child);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/change")
    ResponseEntity<?> editSubParameter(@RequestBody TestChildCreationRequest request) {
        Parameters parentTest = parameterRepository.findById(request.getParentId()).orElseThrow();
        Parameters childTest = parameterRepository.findById(request.getOldChildId()).orElseThrow();
        ParameterChildren child = parameterChildrenRepository.findParameterChildrenByParentAndChild(parentTest, childTest).stream().findFirst().orElseThrow();

        child.setSerialNumber(request.getSerialNumber());
        parameterChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(description = "Un-Set a test as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/remove")
    ResponseEntity<?> removeSubParameter(@RequestBody TestChildCreationRequest request) {
        Parameters parentTest = parameterRepository.findById(request.getParentId()).orElseThrow();
        Parameters childTest = parameterRepository.findById(request.getOldChildId()).orElseThrow();

        if (parentTest.getSubDepartment() != childTest.getSubDepartment()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        List<ParameterChildren> children = parameterChildrenRepository.findParameterChildrenByParentAndChild(parentTest, childTest);
        parameterChildrenRepository.deleteAll(children);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/{parameterId}")
    ResponseEntity<?> updateParameter(@PathVariable Integer parameterId, @RequestBody ParameterCreationRequest request) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        parameter.setParameterName(request.getParameterName());
        parameter.setReportDisplayName(request.getReportDisplayName());
        parameter.setMethod(request.getMethod());
        parameter.setDetails(request.getDetails());
        parameterRepository.save(parameter);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{parameterId}")
    ResponseEntity<?> deleteParameter(@PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        parameterRepository.delete(parameter);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{parameterId}/enable")
    @Operation(description = "Enable a parameter")
    ResponseEntity<?> enableParameter(@PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        parameter.setActive(true);
        parameterRepository.save(parameter);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{parameterId}/disable")
    @Operation(description = "Disable a parameter")
    ResponseEntity<?> disableParameter(@PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        parameter.setActive(false);
        parameterRepository.save(parameter);
        return ResponseEntity.ok().body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    ResponseEntity<?> getEnabledParameters(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<Parameters> parameters = parameterRepository.findByCompanyAndActive(user.getCompany(), true);
        return ResponseEntity.ok(parameters.stream().map(ParameterInfoDTO::fromParameter).toList());
    }

    @GetMapping("/disabled")
    ResponseEntity<?> getDisabledParameters(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<Parameters> parameters = parameterRepository.findByCompanyAndActive(user.getCompany(), false);
        return ResponseEntity.ok(parameters.stream().map(ParameterInfoDTO::fromParameter).toList());
    }

    @PostMapping("/ranges/{parameterId}")
    @Operation(description = "Create a parameter range of a parameter")
    ResponseEntity<?> createParameterRange(@RequestBody ParameterRangeCreationRequest request, @PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        if (parameterRangesRepository.existsParameterRangesByAgeLowerYearAndAgeUpperYearAndParameter(request.getAgeLowerYear(), request.getAgeUpperYear(), parameter)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        ParameterRanges range = ParameterRanges.builder()
                .parameter(parameter)
                .gender(request.getGender())
                .ageLowerYear(request.getAgeLowerYear())
                .ageLowerMonth(request.getAgeLowerMonth())
                .ageLowerDays(request.getAgeLowerDays())
                .ageUpperYear(request.getAgeUpperYear())
                .ageUpperMonth(request.getAgeUpperMonth())
                .ageUpperDays(request.getAgeUpperDays())
                .parameterMethod(request.getParameterMethod())
                .criticalLowerRange(request.getCriticalLowerRange())
                .lowerRange(request.getLowerRange())
                .criticalUpperRange(request.getCriticalUpperRange())
                .upperRange(request.getUpperRange())
                .multipleRange(request.getMultipleRange())
                .remarks(request.getRemarks())
                .unitName(request.getUnitName())
                .defaultValue(request.getDefaultValue())
                .rangeSource(request.getRangeSource())
                .operateSign(request.getOperateSign())
                .operateValue(request.getOperateValue())
                .active(true)
                .build();

        parameterRangesRepository.save(range);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/ranges/{parameterId}")
    @Operation(description = "Get test ranges for a test")
    ResponseEntity<?> getParameterRanges(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer parameterId) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Parameters> parameter = parameterRepository.findById(parameterId);
        if (parameter.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<ParameterRanges> tests = parameterRangesRepository.findParameterRangesByParameter(parameter.get(), PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(tests.getContent().stream().map(ParameterRangeDTO::fromEntity).toList());
    }

    @DeleteMapping("/{parameterRangeId}")
    @Operation(description = "Delete any test range identified by it's test ID")
    ResponseEntity<?> deleteParameterRange(@PathVariable Integer parameterRangeId) {
        ParameterRanges parameterRange = parameterRangesRepository.findById(parameterRangeId).orElseThrow();

        if (!parameterRangesRepository.existsById(parameterRangeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        parameterRangesRepository.delete(parameterRange);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/range/{parameterRangeId}/enable")
    @Operation(description = "Enable a test range")
    ResponseEntity<?> enableParameterRange(@PathVariable Integer parameterRangeId) {
        ParameterRanges parameter = parameterRangesRepository.findById(parameterRangeId).orElseThrow();
        parameter.setActive(true);
        parameterRangesRepository.save(parameter);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/range/{parameterRangeId}/disable")
    @Operation(description = "Disable a test range")
    ResponseEntity<?> disableParameterRange(@PathVariable Integer parameterRangeId) {
        ParameterRanges parameterRange = parameterRangesRepository.findById(parameterRangeId).orElseThrow();
        parameterRange.setActive(false);
        parameterRangesRepository.save(parameterRange);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled/{parameterId}")
    @Operation(description = "Get all enabled test ranges")
    ResponseEntity<?> getEnabledParameterRanges(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer parameterId) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Parameters> test = parameterRepository.findById(parameterId);
        if (test.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<ParameterRanges> results = parameterRangesRepository.findParameterRangesByParameterAndActive(test.get(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent());
    }

    @GetMapping("/disabled/{parameterId}")
    @Operation(description = "Get all enabled test ranges")
    ResponseEntity<?> getDisabledParameterRanges(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer parameterId) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Parameters> test = parameterRepository.findById(parameterId);
        if (test.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<ParameterRanges> results = parameterRangesRepository.findParameterRangesByParameterAndActive(test.get(), false, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent());
    }

    @PutMapping("/child/disable/{testChildMappingId}")
    @Operation(description = "Disable a test child")
    ResponseEntity<?> disableSubTest(@PathVariable Integer testChildMappingId) {

        ParameterChildren child = parameterChildrenRepository.findById(testChildMappingId).orElseThrow();
        child.setActive(false);

        parameterChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/child/enable/{testChildMappingId}")
    @Operation(description = "Enable a test child")
    ResponseEntity<?> enableSubTest(@PathVariable Integer testChildMappingId) {

        ParameterChildren child = parameterChildrenRepository.findById(testChildMappingId).orElseThrow();
        child.setActive(true);

        parameterChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
