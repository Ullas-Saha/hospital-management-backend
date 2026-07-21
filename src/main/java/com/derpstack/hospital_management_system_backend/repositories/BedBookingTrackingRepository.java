package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.BedBookingTracking;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BedBookingTrackingRepository extends JpaRepository<BedBookingTracking,Integer> {
    List<BedBookingTracking> findByIpdAdmission_Id(Integer ipdAdmissionId);
    List<BedBookingTracking> findByIpdAdmission_Id(Integer ipdAdmissionId, Sort sort);
}
