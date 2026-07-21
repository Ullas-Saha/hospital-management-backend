package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ReportEntries;
import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SingleReportEntryDTO {
    Integer id;
    String testName;
    Integer testId;

    String topMostTestName;
    Integer topMostTestId;
    String topMostTestDepartment;
    Integer topMostTestDepartmentId;

    String value;
    TestRanges range;
    CompanyUserMinimalInfoDTO enteredBy;
    String impression;
    Boolean hide;
    String remarks;
    Boolean reEntry;
    String reCheckRemarks;
    Timestamp testDate;

    String lowerRange;
    String upperRange;
    String operateSign;
    String operateValue;
    String unitName;

    String testMethod;
    String lowerAlertRange;
    String upperAlertRange;
    String multipleRange;
    Boolean formatBasedReport;
    String formatValue;


    public static SingleReportEntryDTO fromReportEntry(ReportEntries entry) {
        return SingleReportEntryDTO.builder()
                .id(entry.getId())
                .testName(entry.getTest().getServiceName())
                .testId(entry.getTest().getId())
                .topMostTestName(entry.getTopMostParent().getServiceName())
                .topMostTestId(entry.getTopMostParent().getId())
                .topMostTestDepartment(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getDepartment().getName())
                .topMostTestDepartmentId(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getDepartment().getId())
                .value(entry.getValue())
                .range(entry.getTestRange() == null ? null : entry.getTestRange())
                .enteredBy(CompanyUserMinimalInfoDTO.fromCompanyUsers(entry.getEnteredBy()))
                .impression(entry.getImpression())
                .hide(entry.getHide())
                .remarks(entry.getRemarks())
                .reEntry(entry.getReEntry())
                .reCheckRemarks(entry.getReCheckRemarks())
                .testDate(entry.getTestDate())
                .lowerRange(entry.getLowerRange())
                .upperRange(entry.getUpperRange())
                .operateSign(entry.getOperateSign())
                .operateValue(entry.getOperateValue())
                .unitName(entry.getUnitName())
                .testMethod(entry.getTestMethod())
                .lowerAlertRange(entry.getLowerAlertRange())
                .upperAlertRange(entry.getUpperAlertRange())
                .multipleRange(entry.getMultipleRange())
                .formatBasedReport(entry.getTest().getFormatBasedReport())
                .formatValue(entry.getFormatValue())
                .build();
    }
}
