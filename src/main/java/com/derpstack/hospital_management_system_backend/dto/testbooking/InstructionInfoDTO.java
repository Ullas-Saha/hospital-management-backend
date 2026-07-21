package com.derpstack.hospital_management_system_backend.dto.testbooking;

import com.derpstack.hospital_management_system_backend.entities.Tests;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InstructionInfoDTO {
    String serviceName;
    String instruction;

    public static InstructionInfoDTO from(Tests tests){
        return InstructionInfoDTO.builder()
                .serviceName(tests.getServiceName())
                .instruction(tests.getInstructionForPatient())
                .build();
    }
}
