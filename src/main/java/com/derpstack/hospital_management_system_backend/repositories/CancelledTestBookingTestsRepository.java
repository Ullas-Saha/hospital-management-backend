package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.CancelledTestBookingTests;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CancelledTestBookingTestsRepository extends JpaRepository<CancelledTestBookingTests, Integer> {
    List<CancelledTestBookingTests> findByTestBooking(TestBookings testBooking);
    List<CancelledTestBookingTests> findByTestBookingAndTest_Id(TestBookings testBooking, Integer testId);
}
