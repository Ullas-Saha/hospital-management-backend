package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestMachineDetails;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestMachineDetailDTO {
    Integer id;
    String name;
    String unit;
    String requiredTime;
    Boolean active;

    public static TestMachineDetailDTO fromTestMachineDetails(TestMachineDetails details) {
        return TestMachineDetailDTO.builder()
                .id(details.getId())
                .name(details.getName())
                .unit(details.getUnit())
                .active(details.getActive())
                .requiredTime(details.getRequiredTime())
                .build();
    }
}
