package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterUpdateRequest {
    String parameterName;
    String reportDisplayName;
    String method;
    String details;
}
