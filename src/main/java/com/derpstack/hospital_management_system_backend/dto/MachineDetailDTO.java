package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestMachineDetails;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MachineDetailDTO {
    Integer id;
    Integer testId;
    Boolean active;
    String name;
    String unit;
    String requiredTime;

    MachineDetailDTO fromEntity(TestMachineDetails entity) {
        return MachineDetailDTO.builder()
                .id(entity.getId())
                .testId(entity.getTest().getId())
                .active(entity.getActive())
                .name(entity.getName())
                .unit(entity.getUnit())
                .requiredTime(entity.getRequiredTime())
                .build();
    }
}
