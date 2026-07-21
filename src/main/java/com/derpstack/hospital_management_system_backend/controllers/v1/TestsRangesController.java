package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.TestType;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.models.requestmodels.TestRangeCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.JwtService;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/tests/ranges")
@RequiredArgsConstructor
@Tag(name = "Test range management endpoints", description = "Endpoints used to create, get and delete tests ranges")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TestsRangesController {
    UserPassRepository userPassRepository;
    TestsRepository testsRepository;
    TestRangesRepository testRangesRepository;
    CompanyUserRepository companyUserRepository;

    @PutMapping("/{testRangeId}")
    @Operation(description = "Update a test range")
        ResponseEntity<?> updateTestRange(@RequestBody TestRangeCreationRequest request, @PathVariable Integer testRangeId) {
        TestRanges testRange = testRangesRepository.findById(testRangeId).orElseThrow();

        if (testRange.getTest() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Test not found");
        }

        if (request.getName() != null) testRange.setName(request.getName());
        if (request.getGender() != null) testRange.setGender(request.getGender());
        if (request.getAgeLowerYear() != null) testRange.setAgeLowerYear(request.getAgeLowerYear());
        if (request.getAgeLowerMonth() != null) testRange.setAgeLowerMonth(request.getAgeLowerMonth());
        if (request.getAgeLowerDays() != null) testRange.setAgeLowerDays(request.getAgeLowerDays());
        if (request.getAgeUpperYear() != null) testRange.setAgeUpperYear(request.getAgeUpperYear());
        if (request.getAgeUpperMonth() != null) testRange.setAgeUpperMonth(request.getAgeUpperMonth());
        if (request.getAgeUpperDays() != null) testRange.setAgeUpperDays(request.getAgeUpperDays());
        if (request.getCriticalLowerRange() != null) testRange.setCriticalLowerRange(request.getCriticalLowerRange());
        if (request.getLowerRange() != null) testRange.setLowerRange(request.getLowerRange());
        if (request.getCriticalUpperRange() != null) testRange.setCriticalUpperRange(request.getCriticalUpperRange());
        if (request.getUpperRange() != null) testRange.setUpperRange(request.getUpperRange());
        if (request.getOperateSign() != null) testRange.setOperateSign(request.getOperateSign());
        if (request.getOperateValue() != null) testRange.setOperateValue(request.getOperateValue());
        if (request.getUnitName() != null) testRange.setUnitName(request.getUnitName());
        if (request.getDefaultValue() != null) testRange.setDefaultValue(request.getDefaultValue());
        if (request.getMultipleRange() != null) testRange.setMultipleRange(request.getMultipleRange());
        if (request.getRemarks() != null) testRange.setRemarks(request.getRemarks());

        testRangesRepository.save(testRange);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/ranges/{testId}")
    @Operation(description = "Creates a new Test Range under a test")
    ResponseEntity<?> createTestRange(@PathVariable Integer testId, @RequestBody TestRangeCreationRequest testRangeCreationRequest) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        List<TestRanges> filterRanges = testRangesRepository.findByTestAndAgeLowerYearAndAgeLowerMonthAndAgeLowerDaysAndAgeUpperYearAndAgeUpperMonthAndAgeUpperDaysAndGender(
                test,
                testRangeCreationRequest.getAgeLowerYear(),
                testRangeCreationRequest.getAgeLowerMonth(),
                testRangeCreationRequest.getAgeLowerDays(),
                testRangeCreationRequest.getAgeUpperYear(),
                testRangeCreationRequest.getAgeUpperMonth(),
                testRangeCreationRequest.getAgeUpperDays(),
                testRangeCreationRequest.getGender()
        );

        if (!filterRanges.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Test range already exists for that age");
        }
        TestRanges testRanges = TestRanges.builder()
                .test(test)
                .name(testRangeCreationRequest.getName())
                .gender(testRangeCreationRequest.getGender())
                .ageLowerYear(testRangeCreationRequest.getAgeLowerYear())
                .ageLowerMonth(testRangeCreationRequest.getAgeLowerMonth())
                .ageLowerDays(testRangeCreationRequest.getAgeLowerDays())
                .ageUpperYear(testRangeCreationRequest.getAgeUpperYear())
                .ageUpperMonth(testRangeCreationRequest.getAgeUpperMonth())
                .ageUpperDays(testRangeCreationRequest.getAgeUpperDays())
                .criticalLowerRange(testRangeCreationRequest.getCriticalLowerRange())
                .lowerRange(testRangeCreationRequest.getLowerRange())
                .criticalUpperRange(testRangeCreationRequest.getCriticalUpperRange())
                .upperRange(testRangeCreationRequest.getUpperRange())
                .operateSign(testRangeCreationRequest.getOperateSign())
                .operateValue(testRangeCreationRequest.getOperateValue())
                .unitName(testRangeCreationRequest.getUnitName())
                .defaultValue(testRangeCreationRequest.getDefaultValue())
                .multipleRange(testRangeCreationRequest.getMultipleRange())
                .remarks(testRangeCreationRequest.getRemarks())
                .active(true)
                .build();

        testRangesRepository.save(testRanges);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{testId}")
    @Operation( description = "Get test ranges for a test")
    ResponseEntity<?> getTestRanges( @Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer testId) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Tests> test = testsRepository.findById(testId);
        if (test.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<TestRanges> tests = testRangesRepository.findTestRangesByTestAndActive(test.get(), true, PageRequest.of(offset, limit));

        return ResponseEntity.status(HttpStatus.OK).body(tests.getContent());
    }

    @DeleteMapping("/{testRangeId}")
    @Operation( description = "Delete any test range identified by it's test ID")
    ResponseEntity<?> deleteTestRange( @PathVariable Integer testRangeId) {
        TestRanges testRange = testRangesRepository.findById(testRangeId).orElseThrow();

        if (!testRangesRepository.existsById(testRangeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        testRangesRepository.delete(testRange);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{testRangeId}/enable")
    @Operation(description = "Enable a test range")
    ResponseEntity<?> enableTestRange( @PathVariable Integer testRangeId) {
        TestRanges testRange = testRangesRepository.findById(testRangeId).orElseThrow();
        testRange.setActive(true);
        testRangesRepository.save(testRange);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{testRangeId}/disable")
    @Operation(description = "Disable a test range")
    ResponseEntity<?> disableTestRange( @PathVariable Integer testRangeId) {
        TestRanges testRange = testRangesRepository.findById(testRangeId).orElseThrow();
        testRange.setActive(false);
        testRangesRepository.save(testRange);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled/{testId}")
    @Operation(description = "Get all enabled test ranges")
    ResponseEntity<?> getEnabledTestRanges(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer testId) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Tests> test = testsRepository.findById(testId);
        if (test.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<TestRanges> results = testRangesRepository.findTestRangesByTestAndActive(test.get(),true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().filter(TestRanges::getActive).toList());
    }

    @GetMapping("/disabled/{testId}")
    @Operation(description = "Get all enabled test ranges")
    ResponseEntity<?> getDisabledTestRanges( @Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer testId) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Optional<Tests> test = testsRepository.findById(testId);
        if (test.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Page<TestRanges> results = testRangesRepository.findTestRangesByTestAndActive(test.get(),false, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent());
    }
}
