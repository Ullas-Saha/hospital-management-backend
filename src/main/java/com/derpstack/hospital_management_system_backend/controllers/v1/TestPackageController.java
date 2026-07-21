package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.PackageChargeCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.specifications.TestPackageTestsSpecification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/packages")
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Tag(
        name = "Test Packages Related Endpoints",
        description = "Endpoints for test package related operations"
)
public class TestPackageController {
    TestPackageRepository testPackageRepository;
    CompanyUserRepository companyUserRepository;
    TestsRepository testsRepository;
    TestPackageTestsRepository testPackageTestsRepository;
    AssociatesRepository associatesRepository;
    TestPackageAssociateChargesRepository testPackageAssociateChargesRepository;

    @GetMapping("/")
    @Operation(summary = "Get all test packages", description = "Get all test packages with pagination and filtering by active status")
    public ResponseEntity<?> getAllTestPackages(@RequestParam(defaultValue = "0", required = false) int page, @RequestParam(defaultValue = "10", required = false) int size, @RequestParam(required = false) Boolean active) {
        if (active == null) {
            Page<TestPackage> testPackagePage = testPackageRepository.findAll(PageRequest.of(page, size));
            return ResponseEntity.ok(testPackagePage.getContent().stream().sorted(Comparator.comparing(TestPackage::getId)).toList());
        }

        Page<TestPackage> testPackagePage = testPackageRepository.findByActive(active, PageRequest.of(page, size));
        return ResponseEntity.ok(testPackagePage.getContent());
    }

    @PostMapping("/")
    @Operation(summary = "Create a new test package", description = "Create a new test package with the given details")
    public ResponseEntity<?> addTestPackage(@RequestBody TestPackageCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestPackage testPackage = TestPackage.builder()
                .name(request.getName())
                .details(request.getDetails())
                .company(user.getCompany())
                .active(true)
                .build();
        testPackageRepository.save(testPackage);
        return ResponseEntity.ok("Test package created successfully");
    }

    @PostMapping("/{packageId}/{testId}")
    @Operation(summary = "Add a test to a test package", description = "Add a test to a test package by their IDs")
    public ResponseEntity<?> AddTestToTestPackage(@PathVariable Integer packageId, @PathVariable Integer testId) {
        Tests test = testsRepository.findById(testId).orElseThrow();
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();
        TestPackageTests testPackageTests = TestPackageTests.builder()
                .test(test)
                .testPackage(testPackage)
                .active(true)
                .build();

        testPackage.getTestMappings().add(testPackageTests);

        testPackageRepository.save(testPackage);

        return ResponseEntity.ok("Test package updated successfully");
    }

    @DeleteMapping("/{packageId}/{testId}")
    @Operation(summary = "Delete a test from a test package", description = "Delete a test from a test package by their IDs")
    public ResponseEntity<?> DeleteTestFromTestPackage(@PathVariable Integer packageId, @PathVariable Integer testId) {
        testPackageTestsRepository.deleteByTestPackageIdAndTestId(packageId, testId);
        return ResponseEntity.ok("Test package deleted successfully");
    }

    @GetMapping("/{packageId}")
    @Operation(summary = "Get a test package by ID", description = "Get a all tests under a test package by its ID")
    public ResponseEntity<?> getTestPackage(@PathVariable Integer packageId, @RequestParam(required = false) Boolean active) {
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();

        Specification<TestPackageTests> specification = TestPackageTestsSpecification.filterByCriteria(testPackage, active);

        Page<TestPackageTests> testPackageTestsPage = testPackageTestsRepository.findAll(specification, PageRequest.of(0, 10));
        return ResponseEntity.ok(testPackageTestsPage.stream().map(TestPackageTestInfoDTO::fromTestPackageTest).toList());
    }

    @PostMapping("/{packageId}/charges")
    @Operation(summary = "Add a charge to a test package", description = "Add a charge to a test package by its ID")
    public ResponseEntity<?> addCharge(@PathVariable Integer packageId, @RequestBody PackageChargeCreationRequest request) {
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();
        Associates associate = associatesRepository.findById(request.getAssociateId()).orElseThrow();
        if (testPackageAssociateChargesRepository.existsByTestPackageAndAssociates(testPackage, associate)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Associate already has charge with this package");
        }
        testPackage.getAssociateCharges().add(
                TestPackageAssociateCharges
                        .builder()
                        .testPackage(testPackage)
                        .associates(associate)
                        .charge(request.getCharge())
                        .build()
        );
        testPackageRepository.save(testPackage);
        return ResponseEntity.ok("Charge added successfully");
    }

    @GetMapping("/{packageId}/charges")
    @Operation(summary = "Get all charges for a test package", description = "Get all charges for a test package by its ID")
    public ResponseEntity<?> getCharges(@PathVariable Integer packageId, @RequestParam(required = false, defaultValue = "0") Integer page, @RequestParam(required = false, defaultValue = "10") Integer size) {
        return ResponseEntity.ok(testPackageAssociateChargesRepository.findAllByTestPackageId(packageId, PageRequest.of(page, size)).getContent().stream().map(TestPackageAssociateChargesDTO::fromTestPackageAssociateCharges).toList());
    }

    @GetMapping("/by-associate/{associateId}")
    @Operation(summary = "Get all test packages for an associate", description = "Get all test packages for an associate by their ID")
    public ResponseEntity<?> getTestPackagesByAssociate(@PathVariable Integer associateId, @RequestParam(required = false, defaultValue = "0") Integer page, @RequestParam(required = false, defaultValue = "10") Integer size) {
        return ResponseEntity.ok(testPackageAssociateChargesRepository.findAllByAssociatesId(associateId, PageRequest.of(page, size)).getContent().stream().map(TestPackageAssociateChargesWithPackageInfoDTO::fromTestPackageAssociateCharges).toList());
    }

    @DeleteMapping("/{packageId}/charges/{associateId}")
    @Operation(summary = "Delete a charge from a test package", description = "Delete a charge from a test package by its ID and associate ID")
    public ResponseEntity<?> deleteTestPackageCharge(@PathVariable Integer associateId, @PathVariable Integer packageId) {
        testPackageAssociateChargesRepository.deleteByTestPackageIdAndAssociatesId(packageId, associateId);
        return ResponseEntity.ok("Test package deleted successfully");
    }

    @PutMapping("/{packageId}/charges")
    @Operation(summary = "Update a charge for a test package", description = "Update a charge for a test package by its ID and associate ID")
    public ResponseEntity<?> updateTestPackageCharge( @PathVariable Integer packageId, @RequestBody PackageChargeCreationRequest request) {
        TestPackageAssociateCharges testPackageAssociateCharges = testPackageAssociateChargesRepository.findByTestPackageIdAndAssociatesId(packageId, request.getAssociateId()).orElseThrow();
        testPackageAssociateCharges.setCharge(request.getCharge());
        testPackageAssociateChargesRepository.save(testPackageAssociateCharges);
        return ResponseEntity.ok("Test package updated successfully");
    }

    @PutMapping("/{packageId}")
    @Operation(summary = "Update a test package", description = "Update a test package by its ID")
    public ResponseEntity<?> updateTestPackage(@PathVariable Integer packageId, @RequestBody TestPackageCreationRequest request) {
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();
        if (request.getName() != null )testPackage.setName(request.getName());
        if (request.getDetails() != null)testPackage.setDetails(request.getDetails());
        if (request.getNoOfDaysStay() != null)testPackage.setNoOfDayStay(request.getNoOfDaysStay());
        testPackageRepository.save(testPackage);
        return ResponseEntity.ok("Test package updated successfully");
    }

    @PostMapping("/{packageId}/active")
    @Operation(summary = "Activate a test package", description = "Activate a test package by its ID")
    public ResponseEntity<?> activateTestPackage(@PathVariable Integer packageId) {
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();
        testPackage.setActive(true);
        testPackageRepository.save(testPackage);
        return ResponseEntity.ok("Test package activated successfully");
    }

    @PostMapping("/{packageId}/inactive")
    @Operation(summary = "Deactivate a test package", description = "Deactivate a test package by its ID")
    public ResponseEntity<?> deactivateTestPackage(@PathVariable Integer packageId) {
        TestPackage testPackage = testPackageRepository.findById(packageId).orElseThrow();
        testPackage.setActive(false);
        testPackageRepository.save(testPackage);
        return ResponseEntity.ok("Test package deactivated successfully");
    }

    @PostMapping("/{packageId}/{testId}/active")
    @Operation(summary = "Activate a test in a test package", description = "Activate a test in a test package by their IDs")
    public ResponseEntity<?> activateTestInTestPackage(@PathVariable Integer packageId, @PathVariable Integer testId) {
        TestPackageTests testPackageTests = testPackageTestsRepository.findByTestPackageIdAndTestId(packageId, testId).orElseThrow();
        testPackageTests.setActive(true);
        testPackageTestsRepository.save(testPackageTests);
        return ResponseEntity.ok("Test activated successfully");
    }

    @PostMapping("/{packageId}/{testId}/inactive")
    @Operation(summary = "Deactivate a test in a test package", description = "Deactivate a test in a test package by their IDs")
    public ResponseEntity<?> deactivateTestInTestPackage(@PathVariable Integer packageId, @PathVariable Integer testId) {
        TestPackageTests testPackageTests = testPackageTestsRepository.findByTestPackageIdAndTestId(packageId, testId).orElseThrow();
        testPackageTests.setActive(false);
        testPackageTestsRepository.save(testPackageTests);
        return ResponseEntity.ok("Test deactivated successfully");
    }
}
