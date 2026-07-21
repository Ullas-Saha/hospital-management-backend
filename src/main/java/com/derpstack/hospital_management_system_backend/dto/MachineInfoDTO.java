package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Machines;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class MachineInfoDTO {
    Integer id;

    String name;

    String code;

    Boolean active;

    public static MachineInfoDTO fromMachines(Machines machines) {
        return MachineInfoDTO.builder()
                .id(machines.getId())
                .name(machines.getName())
                .code(machines.getCode())
                .active(machines.getActive())
                .build();
    }
}
