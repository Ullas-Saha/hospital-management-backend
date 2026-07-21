package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.TestPatientInstructions;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PatientInstructionDTO {
    Integer id;
    String details;
    String instruction;
    String languageName;
    Boolean active;

    public static PatientInstructionDTO fromTestPatientInstructions(TestPatientInstructions instructions) {
        return PatientInstructionDTO.builder()
                .id(instructions.getId())
                .details(instructions.getDetails())
                .instruction(instructions.getInstruction())
                .languageName(instructions.getLanguageName())
                .active(instructions.getActive())
                .build();
    }
}
