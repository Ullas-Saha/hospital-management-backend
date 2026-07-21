package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.FormulaComponents;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FormulaComponentInfoDTO {
    TestInfoDTO testInfoDTO;
    String alias;
    Boolean active;

    public static FormulaComponentInfoDTO fromFormulaComponent(TestInfoDTO testDto,FormulaComponents formulaComponents) {
        return FormulaComponentInfoDTO.builder()
                .testInfoDTO(testDto)
                .alias(formulaComponents.getAlias())
                .active(formulaComponents.getActive())
                .build();
    }
}
