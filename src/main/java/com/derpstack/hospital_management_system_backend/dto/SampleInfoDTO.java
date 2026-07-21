package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Samples;
import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SampleInfoDTO {
    Integer id;
    String name;
    String vileDetail;
    Boolean active;

    public static SampleInfoDTO fromSample(Samples sample) {
        return SampleInfoDTO.builder()
                .id(sample.getId())
                .name(sample.getName())
                .vileDetail(sample.getVileDetail())
                .active(sample.getActive())
                .build();
    }
}
