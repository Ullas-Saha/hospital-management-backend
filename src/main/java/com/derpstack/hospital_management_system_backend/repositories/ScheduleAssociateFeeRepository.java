package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.ScheduleAssociateFee;
import com.derpstack.hospital_management_system_backend.entities.ScheduleAssociateFeeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScheduleAssociateFeeRepository extends JpaRepository<ScheduleAssociateFee, ScheduleAssociateFeeId> {
}
