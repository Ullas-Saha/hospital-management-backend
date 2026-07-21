package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "schedule_assistant_fee")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@IdClass(ScheduleAssociateFeeId.class)
public class ScheduleAssociateFee {
    @Id
    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    Doctors doctors;

    @Id
    @ManyToOne
    @JoinColumn(name = "associate_id", nullable = false)
    Associates associates;

    String branch;
    String slots;
    Integer checkUpInterval;
    Double fees;
    Double labProcPercentage;
    Double labProcAmt;
}
