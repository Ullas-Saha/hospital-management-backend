package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReceptionTestInfoDTO {
    Integer id;
    String name;
    String departmentName;
    Integer departmentId;
    Boolean sampleCollected;
    Boolean receivedByLab;
    Boolean worksheetGenerated;
    Boolean entryDone;
    Boolean verified;
    Boolean approved;
    Boolean formatBasedReport;
    ServiceType serviceType;

    CompanyUserMinimalInfoDTO verifiedBy;

    Timestamp sampleCollectedAt;
    Timestamp receivedByLabAt;
    Timestamp worksheetGeneratedAt;
    Timestamp entryDoneAt;
    Timestamp approvedAt;
    Timestamp verifiedAt;

    public static ReceptionTestInfoDTO fromTest(BookingRecordTests test) {
        return ReceptionTestInfoDTO.builder()
                .id(test.getId())
                .name(test.getTest().getServiceName())
                .serviceType(test.getTest().getServiceType())
                .departmentName(test.getTest().getDepartment().getName())
                .departmentId(test.getTest().getDepartment().getId())
                .sampleCollected(test.getSampleCollected())
                .receivedByLab(test.getReceivedByLab())
                .worksheetGenerated(test.getWorksheetGenerated())
                .entryDone(test.getEntryDone())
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
                .formatBasedReport(test.getTest().getFormatBasedReport())
                .build();
    }
}
