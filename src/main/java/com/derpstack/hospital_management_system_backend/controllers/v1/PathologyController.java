package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.entities.TestBookingRemarks;
import com.derpstack.hospital_management_system_backend.models.localmodels.AgeInfo;
import com.derpstack.hospital_management_system_backend.models.requestmodels.MarkMultiWorksheetGeneratedRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.MarkSampleCollectedRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.MarkSampleRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.PathologyService;
import com.derpstack.hospital_management_system_backend.specifications.ReportEntriesSpecification;
import com.derpstack.hospital_management_system_backend.util.AgeCalculatorUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/pathology")
@RequiredArgsConstructor
@Tag(
        name = "Reception Related Endpoints",
        description = "Endpoints used to create, delete and get patient sample records"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathologyController {
    CompanyUserRepository companyUserRepository;
    PatientsRepository patientsRepository;
    SampleCollectionRecordsRepository sampleCollectionRecordsRepository;
    BookingRecordTestsRepository receptionRecordTestsRepository;
    TestRangesRepository testRangesRepository;
    ReportEntryRepository reportEntryRepository;
    TestChildrenRepository testChildrenRepository;
    ParameterChildrenRepository parameterChildrenRepository;
    ReportParameterEntriesRepository reportParameterEntriesRepository;
    TestBookingRemarksRepository testBookingRemarksRepository;
    ParameterRangesRepository parameterRangesRepository;
    private final PathologyService pathologyService;

    @PostMapping("/")
            @Tag(name = "Reception Record Marker", description = "Mark a reception test as collected or received by lab")
            ResponseEntity<?> markReceptionTestsAsCollected(@RequestBody MarkSampleCollectedRequest request, Authentication authentication) {
                CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

                request.getTestIdsCollected().forEach(markSampleRequest -> {
                    if (markSampleRequest.getSampleCollected() == null && markSampleRequest.getReceivedByLab() == null) return;

                    BookingRecordTests receptionRecordTest = receptionRecordTestsRepository.findById(markSampleRequest.getTestId()).orElseThrow();
                    updateReceptionRecord(receptionRecordTest, markSampleRequest);

                    if (Boolean.TRUE.equals(receptionRecordTest.getReceivedByLab())) {
                        processReceivedByLab(receptionRecordTest, user);
                    }
                });

                return ResponseEntity.ok("Marked all tests as collected");
            }

            private void updateReceptionRecord(BookingRecordTests record, MarkSampleRequest request) {
                if (request.getSampleCollected() != null) {
                    record.setSampleCollected(request.getSampleCollected());
                    record.setSampleCollectedAt(Timestamp.from(Instant.now()));
                }
                if (request.getReceivedByLab() != null) {
                    record.setReceivedByLab(request.getReceivedByLab());
                    record.setReceivedByLabAt(Timestamp.from(Instant.now()));
                }
                receptionRecordTestsRepository.save(record);
            }

            public void processReceivedByLab(BookingRecordTests record, CompanyUsers user) {
                Tests testEntity = record.getTest();
                List<TestBookingRemarks> remarks = new ArrayList<>();
                if (testEntity == null || !testEntity.getActive()) return;
                if(testEntity.getFormatBasedReport()!= null && testEntity.getFormatBasedReport()) {
//                    if (!reportEntryRepository.existsByTestAndRecord(testEntity, record.getRecord())) {
                        TestRanges testRange = findTestRanges(testEntity, record);
                        reportEntryRepository.save(ReportEntries.builder()
                                .test(testEntity)
                                .parentChildLink(null)
                                .topMostParent(testEntity)
                                .hide(false)
                                .reEntry(false)
                                .record(record.getRecord())
                                .formatBasedReport(testEntity.getFormatBasedReport())
                                .formatValue(testEntity.getReportTemplate())
                                .active(true)
                                .testRange(testRange)
                                .lowerRange(testRange == null ? null : testRange.getLowerRange())
                                .upperRange(testRange == null ? null : testRange.getUpperRange())
                                .operateSign(testRange == null ? null : testRange.getOperateSign())
                                .operateValue(testRange == null ? null : testRange.getOperateValue())
                                .unitName(testRange == null ? null : testRange.getUnitName())
                                .testMethod(testRange == null ? null : testRange.getTest().getMethod())
                                .lowerAlertRange(testRange == null ? null : testRange.getCriticalLowerRange())
                                .upperAlertRange(testRange == null ? null : testRange.getCriticalUpperRange())
                                .multipleRange(testRange == null ? null : testRange.getMultipleRange())
                                .draft(false)
                                .build());
                        if (!testBookingRemarksRepository.existsByBookingAndTest(record.getRecord(), testEntity)) {
                            testBookingRemarksRepository.save(TestBookingRemarks.builder().booking(record.getRecord()).test(testEntity).build());
                        }

                        return;
//                    }
                }

                List<TestChildren> allChildren = testChildrenRepository.findTestChildrenByParent(testEntity).stream().filter(TestChildren::getActive).toList();
                List<ReportEntries> entries = new ArrayList<>();
                List<ReportParameterEntries> parameterEntries = new ArrayList<>();


                if (allChildren.isEmpty()) {
//                    if (!reportEntryRepository.existsByTestAndRecord(testEntity, record.getRecord())) {
                        TestRanges testRange = findTestRanges(testEntity, record);
                        reportEntryRepository.save(
                                ReportEntries.builder()
                                        .test(testEntity)
                                        .parentChildLink(null)
                                        .topMostParent(testEntity)
                                        .hide(false)
                                        .reEntry(false)
                                        .record(record.getRecord())
                                        .formatBasedReport(testEntity.getFormatBasedReport())
                                        .formatValue(testEntity.getReportTemplate())
                                        .active(true)
                                        .testRange(testRange)
                                        .lowerRange(testRange == null ? null : testRange.getLowerRange())
                                        .upperRange(testRange == null ? null : testRange.getUpperRange())
                                        .operateSign(testRange == null ? null : testRange.getOperateSign())
                                        .operateValue(testRange == null ? null : testRange.getOperateValue())
                                        .unitName(testRange == null ? null : testRange.getUnitName())
                                        .testMethod(testRange == null ? null : testRange.getTest().getMethod())
                                        .lowerAlertRange(testRange == null ? null : testRange.getCriticalLowerRange())
                                        .upperAlertRange(testRange == null ? null : testRange.getCriticalUpperRange())
                                        .multipleRange(testRange == null ? null : testRange.getMultipleRange())
                                        .draft(false)
                                        .build()
                        );

                        if (!testBookingRemarksRepository.existsByBookingAndTest(record.getRecord(), testEntity)){
                            testBookingRemarksRepository.save(TestBookingRemarks.builder().booking(record.getRecord()).test(testEntity).build());
                        }
                        return;
//                    }
                }

                processParameters(allChildren, record, user, parameterEntries, testEntity);
                processChildren(allChildren, record, entries, testEntity);

                if (!testBookingRemarksRepository.existsByBookingAndTest(record.getRecord(), testEntity)){
                    remarks.add(TestBookingRemarks.builder().booking(record.getRecord()).test(testEntity).build());
                }

                reportEntryRepository.saveAll(entries);
                reportParameterEntriesRepository.saveAll(parameterEntries);
                testBookingRemarksRepository.saveAll(remarks);
            }

            private void processParameters(List<TestChildren> allChildren, BookingRecordTests record, CompanyUsers user,
                                           List<ReportParameterEntries> parameterEntries, Tests testEntity) {
                allChildren.stream()
                    .filter(child -> child.getParameters() != null && Boolean.TRUE.equals(child.getActive()))
                    .forEach(parameter -> {
                        List<ParameterChildren> parameterOptions = parameterChildrenRepository.findParameterChildrenByParent(parameter.getParameters().getChild());
                        ParameterRanges parameterRanges = findParameterRanges(parameter, record);

                        if (parameterOptions.isEmpty()) {
                            parameterEntries.add(buildParameterEntry(parameter, parameterRanges, record, user, testEntity));
                        } else {
                            parameterOptions.stream()
                                .filter(option -> Boolean.TRUE.equals(option.getActive()))
                                .forEach(option -> parameterEntries.add(buildParameterEntry(parameter, parameterRanges, record, user, testEntity)));
                        }
                    });
            }

            private void processChildren(List<TestChildren> allChildren, BookingRecordTests record,
                                         List<ReportEntries> entries, Tests topMostTest) {
                allChildren.stream()
                    .filter(child -> child.getChild() != null && Boolean.TRUE.equals(child.getActive()))
                    .forEach(child -> {
                        TestRanges testRange = findTestRanges(child.getChild(), record);
                        List<TestChildren> children = testChildrenRepository.findTestChildrenByParent(child.getChild());
                        processChildren(children, record, entries, topMostTest);
                        if(children.isEmpty()) {
//                            if (!reportEntryRepository.existsByTestAndRecord(child.getChild(), record.getRecord())) {
                                entries.add(buildReportEntry(child, testRange, record, topMostTest));
//                            }
                        }
                    });
            }

            private ParameterRanges findParameterRanges(TestChildren parameter, BookingRecordTests record) {
                Patients patient = record.getRecord().getPatient();
                if (patient.getAge() != null) {
                    return parameterRangesRepository.findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(
                            parameter.getParameters().getChild(),
                            patient.getAge(), patient.getMonth(), patient.getDay()
                    ).orElse(null);
                }
                AgeInfo ageInfo = AgeCalculatorUtil.calculateAgeFromDOB(patient.getDob());
                return parameterRangesRepository.findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(
                    parameter.getParameters().getChild(),
                    ageInfo.getAge(), ageInfo.getMonth(), ageInfo.getDay()
                ).orElse(null);
            }

            private TestRanges findTestRanges(Tests child, BookingRecordTests record) {
                Patients patient = record.getRecord().getPatient();
                if (patient.getAge() != null) {
                    return testRangesRepository.findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(
                            child,
                            patient.getAge(), patient.getMonth(), patient.getDay(),
                            patient.getGender().toUpperCase()
                    ).orElse(null);
                }
                AgeInfo ageInfo = AgeCalculatorUtil.calculateAgeFromDOB(patient.getDob());
                return testRangesRepository.findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(
                    child,
                    ageInfo.getAge(), ageInfo.getMonth(), ageInfo.getDay(),
                    patient.getGender().toUpperCase()
                ).orElse(null);
            }

            private ReportParameterEntries buildParameterEntry(TestChildren parameter, ParameterRanges ranges,
                                                               BookingRecordTests record, CompanyUsers user, Tests testEntity) {
                return ReportParameterEntries.builder()
                    .enteredBy(user)
                    .parentTest(parameter.getParent())
                    .topMostParent(testEntity)
                    .parameterChildLink(parameter)
                    .formatBasedReport(testEntity.getFormatBasedReport())
                    .formatValue(testEntity.getReportTemplate())
                    .parameter(parameter.getParameters().getChild())
                    .active(true)
                    .hide(false)
                    .reEntry(false)
                    .parameterRange(ranges)
                    .record(record.getRecord())
                    .build();
            }

            private ReportEntries buildReportEntry(TestChildren child, TestRanges testRange, BookingRecordTests record, Tests topMostParent) {
                return ReportEntries.builder()
                    .test(child.getChild())
                    .parentChildLink(child)
                    .topMostParent(topMostParent)
                    .hide(false)
                    .reEntry(false)
                    .record(record.getRecord())
                    .formatBasedReport(topMostParent.getFormatBasedReport())
                    .formatValue(topMostParent.getReportTemplate())
                    .active(true)
                    .testRange(testRange)
                        .lowerRange(testRange == null ? null : testRange.getLowerRange())
                        .upperRange(testRange == null ? null : testRange.getUpperRange())
                        .operateSign(testRange == null ? null : testRange.getOperateSign())
                        .operateValue(testRange == null ? null : testRange.getOperateValue())
                        .unitName(testRange == null ? null : testRange.getUnitName())
                        .testMethod(testRange == null ? null : testRange.getTest().getMethod())
                        .lowerAlertRange(testRange == null ? null : testRange.getCriticalLowerRange())
                        .upperAlertRange(testRange == null ? null : testRange.getCriticalUpperRange())
                        .multipleRange(testRange == null ? null : testRange.getMultipleRange())
                        .draft(false)
                    .build();
            }

    @PostMapping("/mark/generated")
    @Tag(name = "Reception Record Marker", description = "Mark a reception test as generated")
    ResponseEntity<?> markReceptionTestsAsGenerated(@RequestBody MarkMultiWorksheetGeneratedRequest request) {
        request.getWorksheets().forEach(markSampleRequest -> {
            if (markSampleRequest.getGenerated() == null) {
                return;
            }
            BookingRecordTests receptionRecordTest = receptionRecordTestsRepository.findById(markSampleRequest.getTestId()).orElseThrow();
            receptionRecordTest.setWorksheetGenerated(markSampleRequest.getGenerated());
            receptionRecordTest.setWorksheetGeneratedAt(Timestamp.from(Instant.now()));
            receptionRecordTestsRepository.save(receptionRecordTest);
        });
        return ResponseEntity.ok("Marked all tests as generated");
    }

    @GetMapping("/records/{recordId}")
    @Tag(name = "Get Record by ID", description = "Get a record by it's ID")
    ResponseEntity<?> getRecordByRecordId(@PathVariable Integer recordId) {
        SampleCollectionRecords record = sampleCollectionRecordsRepository.findById(recordId).orElseThrow();
        return ResponseEntity.ok(record);
    }

    @GetMapping("/records/{patientId}")
    @Tag(name = "Get Records by Patient ID", description = "Get all records by a patient's ID")
    ResponseEntity<?> getRecordsByPatientId(@PathVariable Integer patientId) {
        Patients patient = patientsRepository.findById(patientId).orElseThrow();
        return ResponseEntity.ok(sampleCollectionRecordsRepository.findSampleCollectionRecordsByPatient(patient));
    }

    @GetMapping("/analysis")
    @Tag(name = "Get Analysis", description = "Get analysis of report entries")
    ResponseEntity<?> getPathologyAnalysis(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(pathologyService.getPathologyAnalysisReport(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate)));
    }
}
