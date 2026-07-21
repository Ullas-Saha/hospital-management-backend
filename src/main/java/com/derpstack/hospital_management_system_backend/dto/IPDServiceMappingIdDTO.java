package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmissionServiceMapping;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class IPDServiceMappingIdDTO<T> {
    Integer mappingId;
    Double rate,
            associateRate,
            discPercentage,
            discAmount,
            payable,
            qyt;
    String dateOfBooking;

    T data;

    public static <T> IPDServiceMappingIdDTO<T> from(IPDAdmissionServiceMapping mapping, T data, Double associateRate) {
        return IPDServiceMappingIdDTO.<T>builder()
                .mappingId(mapping.getId())
                .rate(mapping.getRate())
                .associateRate(associateRate)
                .discPercentage(mapping.getDiscPercentage())
                .discAmount(mapping.getDiscAmount())
                .payable(mapping.getPayable())
                .qyt(mapping.getQyt())
                .dateOfBooking(mapping.getDateOfBooking())
                .data(data)
                .build();
    }
}
