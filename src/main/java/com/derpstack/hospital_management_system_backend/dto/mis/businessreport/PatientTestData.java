package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientTestData {
    String serviceName;
    Double rate;
    Double grossTotal;
    Double discount;
    Double netBill;
    Double paid;

    public static PatientTestData from(TestBookingTests test) {
        Double rate = test.getRate() != null ? test.getRate() : 0.0;
        double discount = 0.0;
        if (test.getDiscAmount() != null && test.getDiscAmount() > 0) {
            discount = test.getDiscAmount();
        } else if (test.getDiscPercentage() != null && test.getDiscPercentage() > 0) {
            discount = (rate * test.getDiscPercentage()) / 100;
        }
        return PatientTestData.builder()
                .serviceName(test.getTest().getServiceName())
                .rate(test.getRate())
                .grossTotal(rate)
                .discount(discount)
                .netBill(rate - discount)
                .paid(test.getPayable())
                .build();
    }
}
