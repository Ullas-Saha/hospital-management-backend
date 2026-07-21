package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Samples;
import com.derpstack.hospital_management_system_backend.entities.Units;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UnitInfoDTO {
    Integer id;
    String name;
    Boolean active;

    public static UnitInfoDTO fromUnits(Units unit) {
        return UnitInfoDTO.builder()
                .id(unit.getId())
                .name(unit.getName())
                .active(unit.getActive())
                .build();
    }
}
