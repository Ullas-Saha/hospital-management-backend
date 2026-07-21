package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.helper.TestTreeBuilder;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.IPDServiceService;
import com.derpstack.hospital_management_system_backend.specifications.TestChargeSpecification;
import com.derpstack.hospital_management_system_backend.specifications.TestsSpecification;
import com.derpstack.hospital_management_system_backend.util.NamingUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/v1/tests")
@RequiredArgsConstructor
@Tag(name = "Test management endpoints", description = "Endpoints used to create, get and delete tests and sub-tests")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TestsController {
    TestsRepository testsRepository;
    DepartmentsRepository departmentsRepository;
    CompanyUserRepository companyUserRepository;
    TestTreeBuilder treeBuilder;
    TestChildrenRepository testChildrenRepository;
    PatientExplanatoryNotesRepository patientExplanatoryNotesRepository;
    TestMachineDetailsRepository testMachineDetailsRepository;
    TestSampleDetailsRepository testSampleDetailsRepository;
    TestPatientInstructionsRepository testPatientInstructionsRepository;
    TestChargesRepository testChargesRepository;
    FormulaComponentsRepository formulaComponentsRepository;
    ParameterRepository parameterRepository;
    TestParameterChildrenRepository testParameterChildrenRepository;
    TestRangesRepository testRangesRepository;
    IPDServiceService ipdService;
    AssociatesRepository associatesRepository;

    @PostMapping("/{subDepartmentId}")
    @Operation(description = "Creates a new Test under a department")
    ResponseEntity<?> createTest(Authentication authentication, @RequestBody TestCreationRequest request, @PathVariable Integer subDepartmentId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Departments ownedDepartment = departmentsRepository.findById(subDepartmentId).orElseThrow();

        if (testsRepository.existsByServiceName(request.getServiceName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        Tests test = Tests.builder()
                .company(user.getCompany())
                .singlePageReport(request.getSinglePageReport())
                .headingFlag(request.getHeadingFlag())
                .packageFlag(request.getPackageFlag())
                .formatBasedReport(request.getServiceType() == ServiceType.RADIOLOGY || request.getFormatBasedReport())
                .outsource(request.getOutsource())
                .serviceHomeAvailable(request.getServiceHomeAvailable())
                .gender(request.getGender())
                .serviceName(request.getServiceName())
                .diagnosticReportDisplayName(request.getDiagnosticReportDisplayName())
                .globalServiceName(request.getGlobalServiceName())
                .departmentType(request.getSubDepartmentName())
                .details(request.getDetails())
                .serviceType(request.getServiceType())
                .method(request.getMethod())
                .standardTurnAroundTime(request.getStandardTurnAroundTime())
                .rangeSource(request.getRangeSource())
                .precaution(request.getPrecaution())
                .instructionForPatient(request.getInstructionForPatient())
                .reportTemplate(request.getReportTemplate())
                .testSequence(request.getTestSequence())
                .daysForReporting(request.getDaysForReporting())
                .department(ownedDepartment)
                .active(true)
                .build();

        testsRepository.save(test);

        PatientExplanatoryNotes patientExplanatoryNotes = PatientExplanatoryNotes.builder()
                .note(request.getExplanatoryNote())
                .test(test)
                .active(true)
                .build();
        patientExplanatoryNotesRepository.save(patientExplanatoryNotes);

        for (MachineDetailCreationRequest machineDetailCreationRequest : request.getTestMachines()) {
            TestMachineDetails testMachineDetails = TestMachineDetails.builder()
                    .test(test)
                    .name(machineDetailCreationRequest.getName())
                    .requiredTime(machineDetailCreationRequest.getRequiredTime())
                    .unit(machineDetailCreationRequest.getUnit())
                    .active(true)
                    .build();
            testMachineDetailsRepository.save(testMachineDetails);
        }

        for (SampleDetailCreationRequest sampleDetailCreationRequest : request.getTestSamples()) {
            TestSampleDetails testMachineDetails = TestSampleDetails.builder()
                    .test(test)
                    .name(sampleDetailCreationRequest.getName())
                    .qty(sampleDetailCreationRequest.getQty())
                    .unit(sampleDetailCreationRequest.getUnit())
                    .active(true)
                    .build();
            testSampleDetailsRepository.save(testMachineDetails);
        }

        for (PatientInstructionCreationRequest patientInstructionCreationRequest : request.getPatientInstruction()) {
            TestPatientInstructions testPatientInstructions = TestPatientInstructions.builder()
                    .instruction(patientInstructionCreationRequest.getInstruction())
                    .details(patientInstructionCreationRequest.getDetails())
                    .languageName(patientInstructionCreationRequest.getLanguageName())
                    .test(test)
                    .active(true)
                    .build();
            testPatientInstructionsRepository.save(testPatientInstructions);
        }

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/multi")
    @Operation(description = "Creates a new Test under a department")
    ResponseEntity<?> createMultipleTests(Authentication authentication, @RequestBody MultiTestCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();



        List<Tests> testToAdd = new ArrayList<>();
        for (TestCreationRequestWithDeptID testCreationRequest : request.getTestRequests()) {
            if (testsRepository.existsByServiceName(testCreationRequest.getServiceName())) {
                continue;
            }

            if (testCreationRequest.getDepartmentId() == null) {
                continue;
            }

            Optional<Departments> ownedDepartment = departmentsRepository.findById(testCreationRequest.getDepartmentId());

            if (ownedDepartment.isEmpty()) {
                continue;
            }

            testToAdd.add(Tests.builder()
                    .company(user.getCompany())
                    .singlePageReport(testCreationRequest.getSinglePageReport())
                    .headingFlag(testCreationRequest.getHeadingFlag())
                    .packageFlag(testCreationRequest.getPackageFlag())
                    .formatBasedReport(testCreationRequest.getServiceType() == ServiceType.RADIOLOGY || testCreationRequest.getFormatBasedReport())
                    .outsource(testCreationRequest.getOutsource())
                    .serviceHomeAvailable(testCreationRequest.getServiceHomeAvailable())
                    .gender(testCreationRequest.getGender())
                    .serviceName(testCreationRequest.getServiceName())
                    .diagnosticReportDisplayName(testCreationRequest.getDiagnosticReportDisplayName())
                    .globalServiceName(testCreationRequest.getGlobalServiceName())
                    .departmentType(testCreationRequest.getSubDepartmentName())
                    .details(testCreationRequest.getDetails())
                    .serviceType(testCreationRequest.getServiceType())
                    .method(testCreationRequest.getMethod())
                    .standardTurnAroundTime(testCreationRequest.getStandardTurnAroundTime())
                    .rangeSource(testCreationRequest.getRangeSource())
                    .precaution(testCreationRequest.getPrecaution())
                    .instructionForPatient(testCreationRequest.getInstructionForPatient())
                    .reportTemplate(testCreationRequest.getReportTemplate())
                    .testSequence(testCreationRequest.getTestSequence())
                    .daysForReporting(testCreationRequest.getDaysForReporting())
                    .department(ownedDepartment.get())
                    .active(true)
                    .build());

        }

        testsRepository.saveAll(testToAdd);


        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/edit/{subDepartmentId}")
    @Operation(description = "Creates a new Test under a department")
    ResponseEntity<?> editTest(Authentication authentication, @RequestBody TestEditRequest request, @PathVariable Integer subDepartmentId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Departments ownedDepartment = departmentsRepository.findById(subDepartmentId).orElse(null);

        Tests test = testsRepository.findById(request.getTestId()).orElseThrow();
        if (request.getSinglePageReport() != null) test.setSinglePageReport(request.getSinglePageReport());
        if (request.getHeadingFlag() != null) test.setHeadingFlag(request.getHeadingFlag());
        if (request.getPackageFlag() != null) test.setPackageFlag(request.getPackageFlag());
        if (request.getFormatBasedReport() != null) test.setFormatBasedReport(test.getServiceType() == ServiceType.RADIOLOGY || request.getFormatBasedReport());
        if (request.getOutsource() != null) test.setOutsource(request.getOutsource());
        if (request.getServiceHomeAvailable() != null) test.setServiceHomeAvailable(request.getServiceHomeAvailable());
        if (request.getGender() != null) test.setGender(request.getGender());
        if (request.getServiceName() != null) test.setServiceName(request.getServiceName());
        if (request.getDiagnosticReportDisplayName() != null) test.setDiagnosticReportDisplayName(request.getDiagnosticReportDisplayName());
        if (request.getGlobalServiceName() != null) test.setGlobalServiceName(request.getGlobalServiceName());
        if (request.getSubDepartmentName() != null) test.setDepartmentType(request.getSubDepartmentName());
        if (request.getDetails() != null) test.setDetails(request.getDetails());
        if (request.getServiceType() != null) test.setServiceType(request.getServiceType());
        if (request.getMethod() != null) test.setMethod(request.getMethod());
        if (request.getStandardTurnAroundTime() != null) test.setStandardTurnAroundTime(request.getStandardTurnAroundTime());
        if (request.getRangeSource() != null) test.setRangeSource(request.getRangeSource());
        if (request.getPrecaution() != null) test.setPrecaution(request.getPrecaution());
        if (request.getInstructionForPatient() != null) test.setInstructionForPatient(request.getInstructionForPatient());
        if (request.getReportTemplate() != null) test.setReportTemplate(request.getReportTemplate());
        if (request.getTestSequence() != null) test.setTestSequence(request.getTestSequence());
        if (request.getDaysForReporting() != null) test.setDaysForReporting(request.getDaysForReporting());
        if (ownedDepartment != null) test.setDepartment(ownedDepartment);
        test.setActive(true);

        testsRepository.save(test);
        return ResponseEntity.status(HttpStatus.CREATED).build();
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

    @PostMapping("/{testId}/explanatorynotes/add")
    ResponseEntity<?> addExplanatoryNote(@PathVariable Integer testId, @RequestBody ExplanatoryNoteCreationRequest request) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        PatientExplanatoryNotes note = PatientExplanatoryNotes.builder()
                .note(request.getNote())
                .test(test)
                .active(true)
                .build();

        patientExplanatoryNotesRepository.save(note);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/explanatorynotes/edit/{noteId}")
    ResponseEntity<?> editExplanatoryNote(@PathVariable Integer noteId, @RequestBody ExplanatoryNoteCreationRequest request) {
        PatientExplanatoryNotes note = patientExplanatoryNotesRepository.findById(noteId).orElseThrow();
        note.setNote(request.getNote());
        patientExplanatoryNotesRepository.save(note);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/explanatorynotes/delete/{noteId}")
    ResponseEntity<?> deleteExplanatoryNote(@PathVariable Integer noteId, @RequestBody ExplanatoryNoteCreationRequest request) {
        patientExplanatoryNotesRepository.deleteById(noteId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{testId}/machineDetail/add")
    ResponseEntity<?> addMachineDetail(@PathVariable Integer testId) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        TestMachineDetails machineDetail = TestMachineDetails.builder()
                .test(test)
                .active(true)
                .build();

        TestMachineDetails saved = testMachineDetailsRepository.save(machineDetail);

        return ResponseEntity.ok(TestMachineDetailDTO.fromTestMachineDetails(saved));
    }

    @PutMapping("/machineDetail/edit/{machineDetailId}")
    ResponseEntity<?> editMachineDetail(@PathVariable Integer machineDetailId, @RequestBody MachineDetailCreationRequest request) {
        TestMachineDetails machineDetail = testMachineDetailsRepository.findById(machineDetailId).orElseThrow();
        machineDetail.setName(request.getName());
        machineDetail.setRequiredTime(request.getRequiredTime());
        machineDetail.setUnit(request.getUnit());
        testMachineDetailsRepository.save(machineDetail);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/machineDetail/delete/{machineDetailId}")
    ResponseEntity<?> deleteMachineDetail(@PathVariable Integer machineDetailId) {
        testMachineDetailsRepository.deleteById(machineDetailId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{testId}/sampleDetail/add")
    ResponseEntity<?> addSampleDetail(@PathVariable Integer testId, @RequestBody SampleDetailCreationRequest request) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        TestSampleDetails sampleDetail = TestSampleDetails.builder()
                .test(test)
                .name(request.getName())
                .qty(request.getQty())
                .unit(request.getUnit())
                .active(true)
                .build();

        testSampleDetailsRepository.save(sampleDetail);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/sampleDetail/edit/{sampleDetailId}")
    ResponseEntity<?> editSampleDetail(@PathVariable Integer sampleDetailId, @RequestBody SampleDetailCreationRequest request) {
        TestSampleDetails sampleDetail = testSampleDetailsRepository.findById(sampleDetailId).orElseThrow();
        sampleDetail.setName(request.getName());
        sampleDetail.setQty(request.getQty());
        sampleDetail.setUnit(request.getUnit());
        testSampleDetailsRepository.save(sampleDetail);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/sampleDetail/delete/{sampleDetailId}")
    ResponseEntity<?> deleteSampleDetail(@PathVariable Integer sampleDetailId) {
        testSampleDetailsRepository.deleteById(sampleDetailId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/{testId}/patientInstruction/add")
    ResponseEntity<?> addPatientInstruction(@PathVariable Integer testId, @RequestBody PatientInstructionCreationRequest request) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        TestPatientInstructions patientInstruction = TestPatientInstructions.builder()
                .test(test)
                .instruction(request.getInstruction())
                .details(request.getDetails())
                .languageName(request.getLanguageName())
                .active(true)
                .build();

        testPatientInstructionsRepository.save(patientInstruction);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/patientInstruction/edit/{patientInstructionId}")
    ResponseEntity<?> editPatientInstruction(@PathVariable Integer patientInstructionId, @RequestBody PatientInstructionCreationRequest request) {
        TestPatientInstructions patientInstruction = testPatientInstructionsRepository.findById(patientInstructionId).orElseThrow();
        patientInstruction.setInstruction(request.getInstruction());
        patientInstruction.setDetails(request.getDetails());
        patientInstruction.setLanguageName(request.getLanguageName());
        testPatientInstructionsRepository.save(patientInstruction);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("/patientInstruction/delete/{patientInstructionId}")
    ResponseEntity<?> deletePatientInstruction(@PathVariable Integer patientInstructionId) {
        testPatientInstructionsRepository.deleteById(patientInstructionId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @Operation(description = "Set a test as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/add")
    ResponseEntity<?> createSubTest(@RequestBody TestChildCreationRequest request) {
        Tests parentTest = testsRepository.findById(request.getParentId()).orElseThrow();

        Tests childTest = testsRepository.findById(request.getOldChildId()).orElseThrow();


        if (!testChildrenRepository.findTestChildrenByParentAndChild(parentTest, childTest).isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Test already a child of the parent test");
        }
        if (parentTest.getDepartment().getId() != childTest.getDepartment().getId()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        TestChildren child = TestChildren.builder()
                .parent(parentTest)
                .active(true)
                .serialNumber(request.getSerialNumber())
                .child(childTest)
                .build();

        testChildrenRepository.save(child);

        int currAlias = formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(parentTest, true).size();

        FormulaComponents component = FormulaComponents.builder()
                .test(childTest)
                .alias(String.valueOf(NamingUtil.generateAliasFromNumber(currAlias + 1)))
                .parentTest(parentTest)
                .active(true)
                .build();

        formulaComponentsRepository.save(component);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(description = "Set a parameter as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/parameter/add")
    ResponseEntity<?> createSubParameter(@RequestBody TestChildCreationRequest request) {
        Tests parentTest = testsRepository.findById(request.getParentId()).orElseThrow();

        Parameters childParameter = parameterRepository.findById(request.getOldChildId()).orElseThrow();
        if (!testParameterChildrenRepository.findTestParameterChildrenByParentAndChild(parentTest, childParameter).isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Parameter already a child of the parent test");
        }
        if (parentTest.getDepartment().getId() != childParameter.getSubDepartment().getId()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        TestParameterChildren testParameterChildren = testParameterChildrenRepository.save(
                TestParameterChildren.builder()
                        .parent(parentTest)
                        .child(childParameter)
                        .active(true)
                        .serialNumber(request.getSerialNumber()).build());

        TestChildren child = TestChildren.builder()
                .parent(parentTest)
                .active(true)
                .serialNumber(request.getSerialNumber())
                .parameters(testParameterChildren)
                .build();

        testChildrenRepository.save(child);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PostMapping("/change")
        ResponseEntity<?> editSubTest(@RequestBody TestChildChangeRequest request) {
            Tests parentTest = testsRepository.findById(request.getParentId()).orElseThrow();

            if (!request.getOldChildParameter()) {
                Tests oldChildTest = testsRepository.findById(request.getOldChildId()).orElseThrow();
                TestChildren child = testChildrenRepository.findTestChildrenByParentAndChild(parentTest, oldChildTest)
                        .stream().findFirst().orElseThrow();

                if (request.getNewChildParameter()) {

                    testChildrenRepository.delete(child);
                    if (request.getNewChildId() != null) {
                        Parameters newChildParam = parameterRepository.findById(request.getNewChildId()).orElseThrow();
                        if (!testParameterChildrenRepository.findTestParameterChildrenByParentAndChild(parentTest, newChildParam).isEmpty()) {
                            return ResponseEntity.status(HttpStatus.CONFLICT ).body("The child is already a parameter of the parent test");
                        }
                        testParameterChildrenRepository.save(TestParameterChildren.builder()
                                .parent(parentTest)
                                .active(true)
                                .serialNumber(request.getSerialNumber())
                                .child(newChildParam)
                                .build());
                    }
                } else {
                    if (request.getSerialNumber() != null) child.setSerialNumber(request.getSerialNumber());
                    if (request.getNewChildId() != null) {
                        Tests newChildTest = testsRepository.findById(request.getNewChildId()).orElseThrow();
                        child.setChild(newChildTest);
                    }
                    testChildrenRepository.save(child);
                }
            } else {
                Parameters oldChildParam = parameterRepository.findById(request.getOldChildId()).orElseThrow();
                TestParameterChildren child = testParameterChildrenRepository.findTestParameterChildrenByParentAndChild(parentTest, oldChildParam)
                        .stream().findFirst().orElseThrow();
                if (request.getNewChildParameter()) {
                    if (request.getSerialNumber() != null) child.setSerialNumber(request.getSerialNumber());
                    Parameters childParam = parameterRepository.findById(request.getNewChildId()).orElseThrow();
                    child.setChild(childParam);
                    testParameterChildrenRepository.save(child);
                } else {
                    List<TestChildren> childrenWithThatParameter = testChildrenRepository.findTestChildrenByParentAndParameters(parentTest, child);
                    for (TestChildren testChildren : childrenWithThatParameter) {
                        testChildren.setParameters(null);
                    }
                    testChildrenRepository.saveAll(childrenWithThatParameter);
                    testParameterChildrenRepository.delete(child);
                    if (request.getNewChildId() != null) {
                        Tests newChildTest = testsRepository.findById(request.getNewChildId()).orElseThrow();
                        if (!testChildrenRepository.findTestChildrenByParentAndChild(parentTest, newChildTest).isEmpty()) {
                            return ResponseEntity.status(HttpStatus.CONFLICT).body("The child is already a test of the parent test");
                        }
                        testChildrenRepository.save(TestChildren.builder()
                                .parent(parentTest)
                                .active(true)
                                .serialNumber(request.getSerialNumber())
                                .child(newChildTest)
                                .build());
                    }
                }
            }

            return ResponseEntity.status(HttpStatus.OK).build();
        }

    @Operation(description = "Un-Set a test as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/remove")
    ResponseEntity<?> removeSubTest(@RequestBody TestChildCreationRequest request) {
        Tests parentTest = testsRepository.findById(request.getParentId()).orElseThrow();

        Tests childTest = testsRepository.findById(request.getOldChildId()).orElseThrow();

        if (parentTest.getDepartment() != childTest.getDepartment()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        List<TestChildren> children = testChildrenRepository.findTestChildrenByParentAndChild(parentTest, childTest);

        testChildrenRepository.deleteAll(children);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Operation(description = "Un-Set a parameter as a child of another test. Both tests must belong to the same department.")
    @PostMapping("/parameter/remove")
    ResponseEntity<?> removeParameterSubTest(@RequestBody TestChildCreationRequest request) {
        Tests parentTest = testsRepository.findById(request.getParentId()).orElseThrow();

        Parameters childParameter = parameterRepository.findById(request.getOldChildId()).orElseThrow();

        if (parentTest.getDepartment() != childParameter.getSubDepartment()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        List<TestChildren> children = testChildrenRepository.findTestChildrenByParentAndParameters_Child(parentTest, childParameter);

        testChildrenRepository.deleteAll(children);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/")
    @Operation(description = "Get the top most (root) tests")
    ResponseEntity<?> getRootTests(
            @RequestParam(required = false) String testName,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean isPackageTest,
            @RequestParam(required = false) Instant startDate,
            @RequestParam(required = false) Instant endDate,
            @RequestParam(required = false) Boolean hasCharge,
            @RequestParam(required = false) Integer subDepartment,
            @RequestParam(required = false) Integer department,
            @RequestParam(required = false) List<Integer> excludeIds,
            @RequestParam(name="limit", required = false, defaultValue = "10") Integer limit,
            @RequestParam(name="offset", required = false, defaultValue = "0") Integer offset,
            Authentication authentication
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<Tests> spec = TestsSpecification.filterByCriteria(
                testName,
                active,
                isPackageTest,
                startDate != null ? Timestamp.from(startDate) : null,
                endDate != null ? Timestamp.from(endDate) : null,
                user.getCompany().getId(),
                hasCharge,
                department,
                subDepartment,
                excludeIds
        );
        Page<Tests> tests = testsRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("serviceName").ascending()));

        return ResponseEntity.status(HttpStatus.OK).body(new PaginatedResponse<>(tests.getTotalPages(), tests.getTotalElements(), tests.getNumber(), tests.getSize(), tests.getContent().stream().map((x) -> TestInfoDTOFromTestElements(x, null)).toList()));
    }

    @GetMapping("/childTree/{deptId}")
    @Operation(description = "Get a tree of all tests and sub-tests")
    ResponseEntity<?> getTestTree(@PathVariable Integer deptId) {
        List<TestChildren> tests = testChildrenRepository.findTopMostTestsByDepartmentId(deptId);
        return ResponseEntity.status(HttpStatus.OK).body(tests.stream().map(x -> treeBuilder.buildTreeForSingleTest(x.getParent(), null)).toList());
    }

    @PutMapping("/child/disable/{testChildMappingId}")
    @Operation(description = "Disable a test child")
    ResponseEntity<?> disableSubTest(@PathVariable Integer testChildMappingId) {

        TestChildren child = testChildrenRepository.findById(testChildMappingId).orElseThrow();
        child.setActive(false);

        testChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/child/edit/{testChildMappingId}")
    ResponseEntity<?> editChild(@PathVariable Integer testChildMappingId, @RequestBody ChildEditRequest request) {

        TestChildren child = testChildrenRepository.findById(testChildMappingId).orElseThrow();
        if(request.getSerialNumber() != null) {
            child.setSerialNumber(request.getSerialNumber());
        }
        if (request.getChildId() != null) {
            Tests childTest = testsRepository.findById(request.getChildId()).orElseThrow();
            child.setChild(childTest);
        }

        testChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @PutMapping("/child/enable/{testChildMappingId}")
    @Operation(description = "Enable a test child")
    ResponseEntity<?> enableSubTest(@PathVariable Integer testChildMappingId) {

        TestChildren child = testChildrenRepository.findById(testChildMappingId).orElseThrow();
        child.setActive(true);

        testChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/child/parameter/disable/{testParameterMappingId}")
    @Operation(description = "Disable a parameter child of test")
    ResponseEntity<?> disableSubParameter(@PathVariable Integer testParameterMappingId) {

        TestChildren child = testChildrenRepository.findById(testParameterMappingId).orElseThrow();
        child.setActive(false);

        testChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/child/parameter/enable/{testParameterMappingId}")
    @Operation(description = "Enable a parameter child of test")
    ResponseEntity<?> enableSubParameter(@PathVariable Integer testParameterMappingId) {

        TestChildren child = testChildrenRepository.findById(testParameterMappingId).orElseThrow();
        child.setActive(true);

        testChildrenRepository.save(child);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/childTree/{deptId}/{testId}")
    @Operation(description = "Get a tree of children under a certain test / sub-test")
    ResponseEntity<?> getTestTree(@PathVariable Integer deptId, @PathVariable Integer testId) {
        List<TestChildren> tests = testChildrenRepository.findTopMostTestsByDepartmentIdAndParentId(deptId, testId);
        return ResponseEntity.status(HttpStatus.OK).body(tests.stream().map(x -> treeBuilder.buildTreeForSingleTest(x.getParent(), null)).toList());
    }

    @GetMapping("/{testId}/children")
    @Operation(description = "Get all children tests under a test")
    ResponseEntity<?> getSubTests(@Param("limit") Integer limit, @Param("offset") Integer offset, @RequestParam(required = false) List<Integer> childrenIds, @PathVariable Integer testId) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Tests test = testsRepository.findById(testId).orElseThrow();

        Page<TestChildren> page = childrenIds == null ?
                testChildrenRepository.findTestChildrenByParentOrderBySerialNumberAsc(test, PageRequest.of(offset, limit)) :
                testChildrenRepository.findAllByChild_IdInOrderBySerialNumberAsc(childrenIds, PageRequest.of(offset, limit));
        List<TestInfoDTO> children = page.getContent().stream().filter(x-> x.getChild() != null).toList().stream().map(x -> TestInfoDTOFromTestElements(x.getChild(), x.getSerialNumber(), x.getId(), x.getActive())).toList();
        List<ParameterInfoDTO> parameters = page.getContent().stream().filter(x-> x.getParameters() != null).toList().stream().map(ParameterInfoDTO::fromTestParameterChildren).toList();
        MultiTestChildrenInfoDTO dto = MultiTestChildrenInfoDTO.builder()
                .lastSerialNumber(children.isEmpty() ? null : children.getLast().getSerialNumber())
                .parentId(test.getId())
                .parentName(test.getServiceName())
                .parameters(parameters)
                .children(children)
                .build();

        return ResponseEntity.ok().body(dto);
    }

    @GetMapping("/{testId}")
    @Operation(description = "Get a test by ID")
    ResponseEntity<?> getTestById(@PathVariable Integer testId) {
        Tests test = testsRepository.findById(testId).orElseThrow();
        return ResponseEntity.ok(TestInfoDTOFromTestElements(test, null));
    }

    @GetMapping("/byAssociate/{associateId}")
    @Operation(description = "Get all children tests under a test")
    ResponseEntity<?> getTestsByAssociate(@PathVariable Integer associateId, @RequestParam(required = false) String testName, @RequestParam(defaultValue = "10", required = false) Integer limit, @RequestParam(defaultValue = "0", required = false) Integer offset) {
        Associates associate = associatesRepository.findById(associateId).orElseThrow();
        Specification<TestCharges> spec = TestChargeSpecification.filterByCriteria(associateId, testName, true);
        Page<TestCharges> tests = testChargesRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("tests.serviceName").ascending()));
        List<AssociateTestInfoDTO> testDTOs = tests.stream().map((x) -> AssociateTestInfoDTOFromTestElements(x.getChargeAmount(), x.getTests())).toList();
        List<IPDServiceDTO> ipdServiceDTOS = ipdService.getAllIPDServiceByAssociate(associate, limit, offset)
                .stream()
                .map(x -> IPDServiceDTO.from(x.getService(), x.getAmount(), null))
                .toList();
        return ResponseEntity.status(HttpStatus.OK).body(new AssociateTestCollectionInfoDTO(testDTOs, ipdServiceDTOS));
    }

    @DeleteMapping("/{testId}")
    @Operation(description = "Delete any test identified by it's test ID")
    ResponseEntity<?> deleteDepartment(@PathVariable Integer testId) {
        Optional<Tests> testOpt = testsRepository.findById(testId);
        if (testOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        testsRepository.delete(testOpt.get());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{testId}/enable")
    @Operation(description = "Enable a test")
    ResponseEntity<?> enableTest(@PathVariable Integer testId) {
        Tests testOpt = testsRepository.findById(testId).orElseThrow();
        testOpt.setActive(true);
        testsRepository.save(testOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{testId}/disable")
    @Operation(description = "Disable a test")
    ResponseEntity<?> disableTest(@PathVariable Integer testId) {
        Tests testOpt = testsRepository.findById(testId).orElseThrow();
        testOpt.setActive(false);
        testsRepository.save(testOpt);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(false).build());
    }

    @GetMapping("/enabled")
    @Operation(description = "Get all enabled tests under the company of the token owner")
    ResponseEntity<?> getEnabledTests(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Tests> results = testsRepository.findByCompanyAndActive(user.getCompany(), true, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map((x) -> TestInfoDTOFromTestElements(x, null)).toList());
    }

    @GetMapping("/disabled")
    @Operation(description = "Get all enabled tests under the company of the token owner")
    ResponseEntity<?> getDisabledTests(Authentication authentication, @Param("limit") Integer limit, @Param("offset") Integer offset) {
        if (limit == null || limit < 10) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Tests> results = testsRepository.findByCompanyAndActive(user.getCompany(), false, PageRequest.of(offset, limit));

        return ResponseEntity.ok(results.getContent().stream().map((x) -> TestInfoDTOFromTestElements(x, null)).toList());
    }

    private TestInfoDTO TestInfoDTOFromTestElements(Tests test, Integer serialNumber) {
        List<PatientExplanatoryNotes> notes = patientExplanatoryNotesRepository.findAllByTest(test);
        List<TestPatientInstructions> instructions = testPatientInstructionsRepository.findByTest(test);
        List<TestSampleDetails> sampleDetails = testSampleDetailsRepository.findByTest(test);
        List<TestMachineDetails> machineDetails = testMachineDetailsRepository.findByTest(test);

        return TestInfoDTO.fromTests(test, serialNumber, notes, instructions, sampleDetails, machineDetails, null, null);
    }

    private TestInfoDTO TestInfoDTOFromTestElements(Tests test, Integer serialNumber, Integer testChildrenMappingId, Boolean mappingActive) {
        List<PatientExplanatoryNotes> notes = patientExplanatoryNotesRepository.findAllByTest(test);
        List<TestPatientInstructions> instructions = testPatientInstructionsRepository.findByTest(test);
        List<TestSampleDetails> sampleDetails = testSampleDetailsRepository.findByTest(test);
        List<TestMachineDetails> machineDetails = testMachineDetailsRepository.findByTest(test);

        return TestInfoDTO.fromTests(test, serialNumber, notes, instructions, sampleDetails, machineDetails, testChildrenMappingId, mappingActive);
    }

    private AssociateTestInfoDTO AssociateTestInfoDTOFromTestElements(Double testCharge, Tests test) {
        List<PatientExplanatoryNotes> notes = patientExplanatoryNotesRepository.findAllByTest(test);
        List<TestPatientInstructions> instructions = testPatientInstructionsRepository.findByTest(test);
        List<TestSampleDetails> sampleDetails = testSampleDetailsRepository.findByTest(test);
        List<TestMachineDetails> machineDetails = testMachineDetailsRepository.findByTest(test);

        return AssociateTestInfoDTO.fromTests(testCharge, test, null, notes, instructions, sampleDetails, machineDetails);
    }

    @GetMapping("/charges")
    @Operation(description = "Get all tests that are not chargeable")
    ResponseEntity<?> getNoChargeTests(Authentication authentication,@RequestParam(value = "active", required = false, defaultValue = "true") Boolean active , @RequestParam("charge") Boolean charge, @RequestParam(name = "limit", required = false, defaultValue = "10") Integer limit, @RequestParam(name="offset", required = false, defaultValue = "0") Integer offset) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<Tests> results;
        if (charge) {
            results = testsRepository.findTestsInTestCharges( active, user.getCompany(), PageRequest.of(offset, limit, Sort.by("serviceName").ascending()));
        } else {
            results = testsRepository.findTestsNotInTestCharges( active, user.getCompany(), PageRequest.of(offset, limit, Sort.by("serviceName").ascending()));
        }
        return ResponseEntity.ok(new PaginatedResponse<>(results.getTotalPages(), results.getTotalElements(), results.getNumber(), results.getSize(), results.stream().map((x) -> TestInfoDTOFromTestElements(x, null)).toList()));
    }

    @PutMapping("/{testId}")
    @Operation(description = "update a test")
    ResponseEntity<?> updateTest(@PathVariable Integer testId, @RequestBody TestUpdateRequest request) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        if (request.getSinglePageReport() != null) test.setSinglePageReport(request.getSinglePageReport());
        if (request.getHeadingFlag() != null) test.setHeadingFlag(request.getHeadingFlag());
        if (request.getPackageFlag() != null) test.setPackageFlag(request.getPackageFlag());
        if (request.getFormatBasedReport() != null) test.setFormatBasedReport(request.getFormatBasedReport());
        if (request.getOutsource() != null) test.setOutsource(request.getOutsource());
        if (request.getServiceHomeAvailable() != null) test.setServiceHomeAvailable(request.getServiceHomeAvailable());
        if (request.getGender() != null) test.setGender(request.getGender());
        if (request.getServiceName() != null) test.setServiceName(request.getServiceName());
        if (request.getDiagnosticReportDisplayName() != null) test.setDiagnosticReportDisplayName(request.getDiagnosticReportDisplayName());
        if (request.getGlobalServiceName() != null) test.setGlobalServiceName(request.getGlobalServiceName());
        if (request.getDetails() != null) test.setDetails(request.getDetails());
        if (request.getServiceType() != null) test.setServiceType(request.getServiceType());
        if (request.getMethod() != null) test.setMethod(request.getMethod());
        if (request.getStandardTurnAroundTime() != null) test.setStandardTurnAroundTime(request.getStandardTurnAroundTime());
        if (request.getRangeSource() != null) test.setRangeSource(request.getRangeSource());
        if (request.getPrecaution() != null) test.setPrecaution(request.getPrecaution());
        if (request.getInstructionForPatient() != null) test.setInstructionForPatient(request.getInstructionForPatient());
        if (request.getReportTemplate() != null) test.setReportTemplate(request.getReportTemplate());
        if (request.getTestSequence() != null) test.setTestSequence(request.getTestSequence());
        if (request.getDaysForReporting() != null) test.setDaysForReporting(request.getDaysForReporting());
        if (request.getDepartmentId() != null) {
            Departments departments = departmentsRepository.findById(request.getDepartmentId()).orElseThrow();
            test.setDepartment(departments);
        }

        List<PatientExplanatoryNotes> explanatoryNote = patientExplanatoryNotesRepository.findAllByTest(test);

        if (request.getExplanatoryNote() != null) {
            if (!explanatoryNote.isEmpty()) {
                PatientExplanatoryNotes existingNote = explanatoryNote.getFirst();
                existingNote.setNote(request.getExplanatoryNote());
                patientExplanatoryNotesRepository.save(existingNote);
            } else {
                PatientExplanatoryNotes note = PatientExplanatoryNotes.builder()
                        .test(test)
                        .note(request.getExplanatoryNote())
                        .active(true)
                        .build();
                patientExplanatoryNotesRepository.save(note);
            }
        }
        testsRepository.save(test);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

//    Boolean checkIfTestLeafHasTestCharges(Tests test) {
//        boolean flag = false;
//        List<TestChildren> testChildren = testChildrenRepository.findTestChildrenByParent(test);
//        if (testChildren.isEmpty()) {
//            flag = !testRangesRepository.findTestRangesByTest(test).isEmpty();
//            return flag;
//        } else {
//            for (TestChildren child : testChildren) {
//                if (child.getChild() == null) {
//                    continue;
//                }
//                if (checkIfTestLeafHasTestCharges(child.getChild())) {
//                    flag = true;
//                } else {
//                    flag = false;
//                }
//            }
//        }
//        return flag;
//    }
}
