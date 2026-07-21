package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterCreationRequest {
    String parameterName;
    String reportDisplayName;
    String serviceType;
    String method;
    String details;
}
