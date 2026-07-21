package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScheduleCreationRequest {
    String branch;
    String slots;
    Integer checkUpInterval;
    Double fees;
    Double labProcPercentage;
    Double labProcAmt;
    Boolean docOnCall;
    Boolean deactiveSchedule;
    String paymentMode;
    String paymentFrequency;
    String appointmentMode;
    String webActivity;
    List<ScheduleEntryCreationRequest> entries;
}