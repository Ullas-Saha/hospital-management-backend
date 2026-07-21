package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TestTreeNodeWithEntryDTO {
    Integer id;
    Integer testId;
    String name;
    String formatValue;
    Boolean formatBasedReport;
    DepartmentMinimalInfoDTO department;
    List<TestTreeNodeWithEntryDTO> children;
    List<TestTreeNodeWithEntryDTO> parameters;
    List<SingleReportEntryDTO> reportEntries;
    List<SingleParameterReportEntryDTO> parametersEntries;
}
