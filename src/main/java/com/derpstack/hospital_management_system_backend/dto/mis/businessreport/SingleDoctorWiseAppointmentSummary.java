package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SingleDoctorWiseAppointmentSummary {
    Integer doctorId;
    String name;
    String positon;
    String speciality;
    String phone;
    Double grossTotal;
    Double discount;
    Double netBill;
    Double due;
    Double paid;
}
