package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Initials;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InitialInfoDTO {
    Integer id;
    String gender;
    String initial;
    Boolean active;

    public static InitialInfoDTO fromEntity(Initials initials) {
        return InitialInfoDTO.builder()
                .id(initials.getId())
                .initial(initials.getInitial())
                .gender(initials.getGender())
                .active(initials.getActive())
                .build();
    }
}
