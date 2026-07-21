package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ReportEntries;
import com.derpstack.hospital_management_system_backend.entities.ReportParameterEntries;
import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SingleParameterReportEntryDTO {
    Integer id;
    String parameterName;
    String value;
    Integer parameterId;
    CompanyUserMinimalInfoDTO enteredBy;
    String impression;
    Boolean hide;
    String remarks;
    Boolean reEntry;
    String reCheckRemarks;
    Timestamp testDate;

    String topMostTestName;
    Integer topMostTestId;
    String topMostTestDepartment;
    Integer topMostTestDepartmentId;

    String lowerRange;
    String upperRange;
    String operateSign;
    String operateValue;
    String unitName;

    String testMethod;
    String lowerAlertRange;
    String upperAlertRange;
    String multipleRange;

    public static SingleParameterReportEntryDTO fromReportEntry(ReportParameterEntries entry) {
        return SingleParameterReportEntryDTO.builder()
                .id(entry.getId())
                .parameterName(entry.getParameter().getParameterName())
                .parameterId(entry.getParameter().getId())
                .value(entry.getValue())
                .enteredBy(CompanyUserMinimalInfoDTO.fromCompanyUsers(entry.getEnteredBy()))
                .impression(entry.getImpression())
                .hide(entry.getHide())
                .remarks(entry.getRemarks())
                .reEntry(entry.getReEntry())
                .reCheckRemarks(entry.getReCheckRemarks())
                .testDate(entry.getTestDate())
                .topMostTestName(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getServiceName())
                .topMostTestId(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getId())
                .topMostTestDepartment(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getDepartment().getName())
                .topMostTestDepartmentId(entry.getTopMostParent() == null ? null : entry.getTopMostParent().getDepartment().getId())
                .lowerRange(entry.getLowerRange())
                .upperRange(entry.getUpperRange())
                .operateSign(entry.getOperateSign())
                .operateValue(entry.getOperateValue())
                .unitName(entry.getUnitName())
                .testMethod(entry.getTestMethod())
                .lowerAlertRange(entry.getLowerAlertRange())
                .upperAlertRange(entry.getUpperAlertRange())
                .multipleRange(entry.getMultipleRange())
                .build();
    }
}
