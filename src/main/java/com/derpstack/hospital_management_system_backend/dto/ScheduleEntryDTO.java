package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.enums.ScheduleDays;
import lombok.Builder;
import lombok.Data;
import com.derpstack.hospital_management_system_backend.entities.ScheduleEntries;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class ScheduleEntryDTO {
    Integer id;
    ScheduleDays day;
    LocalTime startTime;
    LocalTime endTime;
    Integer maxPatients;

    public static ScheduleEntryDTO fromEntity(ScheduleEntries entry) {
        return ScheduleEntryDTO.builder()
                .id(entry.getId())
                .day(entry.getDay())
                .startTime(entry.getStartTime())
                .endTime(entry.getEndTime())
                .maxPatients(entry.getMaxPatients())
                .build();
    }
}