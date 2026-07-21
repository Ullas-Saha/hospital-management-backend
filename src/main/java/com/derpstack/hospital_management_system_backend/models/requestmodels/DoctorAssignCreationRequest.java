package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorAssignCreationRequest {
    Boolean applicableOnReport;
    Boolean applicableOnSign;
    Boolean bedSideTest;
    Boolean nonBedSideTest;
    Boolean applicationOnStamp;
    String doctorSpeciality;
    Integer departmentId;
}