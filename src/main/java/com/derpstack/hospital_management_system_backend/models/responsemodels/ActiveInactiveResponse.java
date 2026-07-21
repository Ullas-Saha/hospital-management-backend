package com.derpstack.hospital_management_system_backend.models.responsemodels;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActiveInactiveResponse {
    @NotNull
    Boolean status;
}
