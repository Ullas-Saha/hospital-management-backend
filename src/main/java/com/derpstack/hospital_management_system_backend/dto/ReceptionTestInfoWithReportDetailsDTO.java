package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.dto.testbooking.TestBookingRemarkDTO;
import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.CancelledTestBookingTests;
import com.derpstack.hospital_management_system_backend.entities.PatientExplanatoryNotes;
import com.derpstack.hospital_management_system_backend.entities.TestBookingPayments;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReceptionTestInfoWithReportDetailsDTO{
    List<TestsSampleDetailDTO> samples;
    List<CancelledTestBookingTestsDTO> cancelledTests;
    List<TestBookingPaymentsDto> payments;
    Integer id;
    String name;
    String departmentName;
    Boolean sampleCollected;
    Boolean receivedByLab;
    Boolean worksheetGenerated;
    Boolean entryDone;
    Boolean verified;
    Boolean approved;
    String enteredBy;

    CompanyUserMinimalInfoDTO verifiedBy;

    Timestamp sampleCollectedAt;
    Timestamp receivedByLabAt;
    Timestamp worksheetGeneratedAt;
    Timestamp entryDoneAt;
    Timestamp approvedAt;
    Timestamp verifiedAt;

    Boolean singlePageReport,
            headingFlag,
            packageFlag,
            formatBasedReport;

    Integer testSequence;

    TestTreeNodeWithEntryDTO testEntryTree;

    List<PatientExplanatoryNoteDTO> explanatoryNotes;
    String remarks;
    String corporateCode;

    public static ReceptionTestInfoWithReportDetailsDTO fromTest(BookingRecordTests test, List<TestsSampleDetailDTO> samples, List<PatientExplanatoryNotes> notes, TestTreeNodeWithEntryDTO testEntryTree, List<CancelledTestBookingTests> cancelledTests, List<TestBookingPayments> payments, List<TestBookingRemarkDTO> remarks, String corporateCode) {
        return ReceptionTestInfoWithReportDetailsDTO.builder()
                .id(test.getId())
                .remarks(remarks.stream().filter(x -> x.getTestId().equals(test.getTest().getId()))
                        .map(TestBookingRemarkDTO::getRemark)
                        .filter(Objects::nonNull)
                        .findFirst().orElse(null))
                .name(test.getTest().getServiceName())
                .departmentName(test.getTest().getDepartment().getName())
                .sampleCollected(test.getSampleCollected())
                .receivedByLab(test.getReceivedByLab())
                .worksheetGenerated(test.getWorksheetGenerated())
                .entryDone(test.getEntryDone())
                .enteredBy((testEntryTree == null || testEntryTree.getReportEntries().isEmpty()) ? null : testEntryTree.getReportEntries().getFirst().getEnteredBy().getName())
                .verified(test.getVerified())
                .approved(test.getApproved())
                .verifiedBy(test.getVerifiedBy() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .id(test.getVerifiedBy().getId())
                        .name(test.getVerifiedBy().getName())
                        .build())
                .sampleCollectedAt(test.getSampleCollectedAt())
                .receivedByLabAt(test.getReceivedByLabAt())
                .worksheetGeneratedAt(test.getWorksheetGeneratedAt())
                .entryDoneAt(test.getEntryDoneAt())
                .approvedAt(test.getApprovedAt())
                .verifiedAt(test.getVerifiedAt())
                .samples(samples)
                .singlePageReport(test.getTest().getSinglePageReport())
                .headingFlag(test.getTest().getHeadingFlag())
                .packageFlag(test.getTest().getPackageFlag())
                .formatBasedReport(test.getTest().getFormatBasedReport())
                .explanatoryNotes(notes.stream().map(PatientExplanatoryNoteDTO::fromPatientExplanatoryNotes).toList())
                .testSequence(test.getTest().getTestSequence())
                .testEntryTree(testEntryTree)
                .cancelledTests(cancelledTests.stream().map(CancelledTestBookingTestsDTO::fromEntity)
                        .toList())
                .corporateCode(corporateCode)
                .payments(payments.stream().map(TestBookingPaymentsDto::fromEntity).toList())
                .build();
    }
}
