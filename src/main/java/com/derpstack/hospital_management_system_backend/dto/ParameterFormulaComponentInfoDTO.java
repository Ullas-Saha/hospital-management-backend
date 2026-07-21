package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.FormulaComponents;
import com.derpstack.hospital_management_system_backend.entities.ParameterFormulaComponents;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterFormulaComponentInfoDTO {
    ParameterInfoDTO parameterInfoDTO;
    String alias;
    Boolean active;

    public static ParameterFormulaComponentInfoDTO fromFormulaComponent(ParameterInfoDTO testDto, ParameterFormulaComponents formulaComponents) {
        return ParameterFormulaComponentInfoDTO.builder()
                .parameterInfoDTO(testDto)
                .alias(formulaComponents.getAlias())
                .active(formulaComponents.getActive())
                .build();
    }
}
