package com.derpstack.hospital_management_system_backend;

import com.derpstack.hospital_management_system_backend.dto.CompanyUserMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.DepartmentMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.PatientInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.TestTreeNodeWithEntryDTO;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportEntryTree {
    String regId;
    String bookingId;
    String billId;
    @Setter
    List<TestTreeNodeWithEntryDTO> testTrees;
    CompanyUserMinimalInfoDTO associate;
    PatientInfoDTO patient;
}
