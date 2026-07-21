package com.derpstack.hospital_management_system_backend.models.responsemodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssociateCostBreakDown {
    Double totalCost;
    Double patientDiscount;
    Double payable;
}
