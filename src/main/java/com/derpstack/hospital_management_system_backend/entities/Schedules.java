package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "schedules")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Schedules {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "doctor", referencedColumnName = "id", nullable = false)
    Doctors doctor;

    @ManyToOne
    @JoinColumn(name = "company", referencedColumnName = "id", nullable = false)
    Companies company;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    List<ScheduleEntries> entries;

    Boolean docOnCall;
    Boolean deactiveSchedule;
    String paymentMode;
    String paymentFrequency;
    String appointmentMode;
    String webActivity;
}