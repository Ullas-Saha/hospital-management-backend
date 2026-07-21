package com.derpstack.hospital_management_system_backend.entities;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ScheduleAssociateFeeId implements Serializable {
    Doctors doctors;
    Associates associates;
}
