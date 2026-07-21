package com.derpstack.hospital_management_system_backend.dto;

import lombok.Builder;
import lombok.Data;
import com.derpstack.hospital_management_system_backend.entities.Schedules;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ScheduleDTO {
    Integer id;
    Integer doctorId;
    String doctorName;
    String doctorPosition;
    Boolean docOnCall;
    Boolean deactiveSchedule;
    String paymentMode;
    String paymentFrequency;
    String appointmentMode;
    String webActivity;
    List<ScheduleEntryDTO> entries;

    public static ScheduleDTO fromEntity(Schedules schedule, List<ScheduleEntryDTO> entries) {
        return getHalfBuilder(schedule)
                .entries(entries)
                .build();
    }

    public static ScheduleDTO fromEntity(Schedules schedule) {
        return
                getHalfBuilder(schedule)
                .entries(schedule.getEntries().stream().map(ScheduleEntryDTO::fromEntity).toList())
                .build();
    }

    private static ScheduleDTOBuilder getHalfBuilder(Schedules schedule){
        return ScheduleDTO.builder()
                .id(schedule.getId())
                .doctorId(schedule.getDoctor().getId())
                .doctorName(schedule.getDoctor().getCompanyUser().getName())
                .doctorPosition(schedule.getDoctor().getPosition())
                .docOnCall(schedule.getDocOnCall())
                .deactiveSchedule(schedule.getDeactiveSchedule())
                .paymentMode(schedule.getPaymentMode())
                .paymentFrequency(schedule.getPaymentFrequency())
                .appointmentMode(schedule.getAppointmentMode())
                .webActivity(schedule.getWebActivity());
    }
}