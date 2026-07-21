package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestBookingPackages;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestBookingPackagesRepository extends JpaRepository<TestBookingPackages, Integer> {
    List<TestBookingPackages> findByTestBooking(TestBookings testBooking);
}
