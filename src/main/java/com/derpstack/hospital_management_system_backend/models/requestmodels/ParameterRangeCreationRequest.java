package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterRangeCreationRequest {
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
}