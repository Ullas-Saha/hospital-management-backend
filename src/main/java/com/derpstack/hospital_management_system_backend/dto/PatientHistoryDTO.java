package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ReportEntries;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientHistoryDTO {
    Integer patientId;
    String patientName;
    Integer testId;
    String testName;
    List<SingleReportEntryHistory> history;

    public static PatientHistoryDTO from(List<ReportEntries> reportEntries){
        return PatientHistoryDTO.builder()
                .patientId(reportEntries.getFirst().getRecord().getPatient().getId())
                .patientName(reportEntries.getFirst().getRecord().getPatient().getName())
                .testId(reportEntries.getFirst().getTest().getId())
                .testName(reportEntries.getFirst().getTest().getServiceName())
                .history(reportEntries.stream().map(SingleReportEntryHistory::from).toList())
                .build();
    }
}
