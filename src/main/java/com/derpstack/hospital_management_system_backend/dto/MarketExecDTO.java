package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.MarketExec;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarketExecDTO {
    Integer id;
    String name;
    String phone;
    String email;
    String address;

    public static MarketExecDTO from(MarketExec exec) {
        return MarketExecDTO.builder()
                .id(exec.getId())
                .name(exec.getName())
                .phone(exec.getPhone())
                .email(exec.getEmail())
                .address(exec.getAddress())
                .build();
    }
}
