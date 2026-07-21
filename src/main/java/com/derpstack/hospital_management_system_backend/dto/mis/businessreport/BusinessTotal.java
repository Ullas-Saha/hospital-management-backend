package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BusinessTotal {
    Double grossTotal;
    @Setter
    Double discount;
    Double netBill;
    Double paid;
    Double byCash;
    Double byCard;
    Double byOnline;
    Double due;
    @Setter
    Double totalRate;
}
