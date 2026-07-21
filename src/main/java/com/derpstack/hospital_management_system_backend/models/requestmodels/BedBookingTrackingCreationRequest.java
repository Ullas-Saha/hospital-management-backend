package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record BedBookingTrackingCreationRequest(
        String reason,
        Integer bedId
) {

}
