package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssociateTestChargeDTO {
    Integer testId;
    String testName;
    Double charge;
}
