package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.dto.RecordEntryInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.SingleParameterReportEntryDTO;
import com.derpstack.hospital_management_system_backend.dto.SingleReportEntryDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepartmentBasedReportData {
    String departmentName;
    List<SingleReportEntryDTO> entries;
    List<SingleParameterReportEntryDTO> parameterEntries;
}
