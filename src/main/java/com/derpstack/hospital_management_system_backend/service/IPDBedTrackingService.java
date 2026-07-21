package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.BedBookingTrackingDTO;

import java.util.List;

public interface IPDBedTrackingService {
    List<BedBookingTrackingDTO> getAllBedTrackingRecords(Integer ipdAdmissionId);
    BedBookingTrackingDTO createBedTrackingRecord(Integer ipdAdmissionId, Integer bedId, String reason);
}
