package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ParameterRanges;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterRangeDTO {
    Integer id;
    String gender;
    Integer ageLowerYear;
    Integer ageLowerMonth;
    Integer ageLowerDays;
    Integer ageUpperYear;
    Integer ageUpperMonth;
    Integer ageUpperDays;
    String parameterMethod;
    String criticalLowerRange;
    String lowerRange;
    String criticalUpperRange;
    String upperRange;
    String multipleRange;
    String remarks;
    String unitName;
    String defaultValue;
    String rangeSource;
    String operateSign;
    String operateValue;

    public static ParameterRangeDTO fromEntity(ParameterRanges parameterRanges) {
        return ParameterRangeDTO.builder()
                .id(parameterRanges.getId())
                .gender(parameterRanges.getGender())
                .ageLowerYear(parameterRanges.getAgeLowerYear())
                .ageLowerMonth(parameterRanges.getAgeLowerMonth())
                .ageLowerDays(parameterRanges.getAgeLowerDays())
                .ageUpperYear(parameterRanges.getAgeUpperYear())
                .ageUpperMonth(parameterRanges.getAgeUpperMonth())
                .ageUpperDays(parameterRanges.getAgeUpperDays())
                .parameterMethod(parameterRanges.getParameterMethod())
                .criticalLowerRange(parameterRanges.getCriticalLowerRange())
                .lowerRange(parameterRanges.getLowerRange())
                .criticalUpperRange(parameterRanges.getCriticalUpperRange())
                .upperRange(parameterRanges.getUpperRange())
                .multipleRange(parameterRanges.getMultipleRange())
                .remarks(parameterRanges.getRemarks())
                .unitName(parameterRanges.getUnitName())
                .defaultValue(parameterRanges.getDefaultValue())
                .rangeSource(parameterRanges.getRangeSource())
                .operateSign(parameterRanges.getOperateSign())
                .operateValue(parameterRanges.getOperateValue())
                .build();
    }
}