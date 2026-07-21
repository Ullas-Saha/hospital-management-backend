package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.BedBookingTracking;

import java.sql.Timestamp;

public record BedBookingTrackingDTO(
        Integer id,
        BedDTO bed,
        String reason,
        Boolean active,
        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static BedBookingTrackingDTO from(BedBookingTracking bedBookingTracking) {
        return new BedBookingTrackingDTO(
                bedBookingTracking.getId(),
                BedDTO.from(bedBookingTracking.getBed()),
                bedBookingTracking.getReason(),
                bedBookingTracking.getActive(),
                bedBookingTracking.getCreatedAt(),
                bedBookingTracking.getUpdatedAt()
        );
    }
}
