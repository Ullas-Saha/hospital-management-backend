package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssociateChargeDTO {
    Double overAllCharge;
    List<AssociateTestChargeDTO> testCharges;
}
