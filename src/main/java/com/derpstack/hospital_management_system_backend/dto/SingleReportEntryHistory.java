package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ReportEntries;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SingleReportEntryHistory {
    Timestamp recordedAt;
    String value;

    public static SingleReportEntryHistory from(ReportEntries reportEntries) {
        return SingleReportEntryHistory.builder()
                .recordedAt(reportEntries.getUpdatedAt())
                .value(reportEntries.getValue())
                .build();
    }
}
