package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorWiseReport {
    List<SingleDoctorWiseAppointmentSummary> perDoctor;
    DoctorWiseAppointmentSummary overall;
}
