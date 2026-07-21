package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.DoctorApprovals;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorApprovalRepository extends JpaRepository<DoctorApprovals, Integer> {
    List<DoctorApprovals> findByTestBooking(TestBookings testBooking);
    List<DoctorApprovals> findByTestBookingAndDoctor(TestBookings bookings, Doctors doctors);
}
