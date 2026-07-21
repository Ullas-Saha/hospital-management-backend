package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestBookingRemarksRepository extends JpaRepository<com.derpstack.hospital_management_system_backend.entities.TestBookingRemarks, Integer> {
    List<com.derpstack.hospital_management_system_backend.entities.TestBookingRemarks> findByBooking(TestBookings booking);

    boolean existsByBookingAndTest(TestBookings booking, Tests test);

}
