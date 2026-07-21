package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.ScheduleDays;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalTime;

@Entity
@Table(name = "schedule_entries")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ScheduleEntries {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "schedule", referencedColumnName = "id", nullable = false)
    Schedules schedule;

    @Enumerated(EnumType.STRING)
    ScheduleDays day;
    LocalTime startTime;
    LocalTime endTime;
    Integer maxPatients;
}