package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestSampleDetails;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestsSampleDetailDTO {
    Integer id;
    String name;
    Boolean active;
    String unit;
    Integer qty;

    public static TestsSampleDetailDTO fromTestSampleDetails(TestSampleDetails details) {
        return TestsSampleDetailDTO.builder()
                .id(details.getId())
                .name(details.getName())
                .active(details.getActive())
                .unit(details.getUnit())
                .qty(details.getQty())
                .build();
    }
}
