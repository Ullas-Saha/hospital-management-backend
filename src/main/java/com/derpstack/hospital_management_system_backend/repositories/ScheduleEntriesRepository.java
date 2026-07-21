package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.ScheduleEntries;
import com.derpstack.hospital_management_system_backend.entities.Schedules;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleEntriesRepository extends JpaRepository<ScheduleEntries, Integer> {
    List<ScheduleEntries> findBySchedule(Schedules schedule);
}
