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
public class RecordEntryInfoDTO {
    AssociateInfoDTO associate;
    PatientInfoDTO patient;
    List<SingleReportEntryDTO> entries;
    List<SingleParameterReportEntryDTO> parameterEntries;
    List<BookingRecordTestInfoDTO> bookingRecordTests;
}
