package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ReportEntryNodeDTO {
    Integer testId;
    String testName;
    String testValue;
    TestRanges testRange;
    List<ReportEntryNodeDTO> children;
}
