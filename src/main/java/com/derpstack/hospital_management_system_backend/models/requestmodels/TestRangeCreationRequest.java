package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.TestType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class TestRangeCreationRequest {
    String name;

    @NotNull
    String gender;
    Integer ageLowerYear,
            ageLowerMonth,
            ageLowerDays,
            ageUpperYear,
            ageUpperMonth,
            ageUpperDays;
    String criticalLowerRange,
            lowerRange,
            criticalUpperRange,
            upperRange,
            operateSign,
            operateValue,
            unitName,
            defaultValue,
            rangeSource,
            multipleRange,
            remarks;
}
