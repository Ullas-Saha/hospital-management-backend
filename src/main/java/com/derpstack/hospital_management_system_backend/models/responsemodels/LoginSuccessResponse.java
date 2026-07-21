package com.derpstack.hospital_management_system_backend.models.responsemodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginSuccessResponse {
    String session;
    String refresh;
}
