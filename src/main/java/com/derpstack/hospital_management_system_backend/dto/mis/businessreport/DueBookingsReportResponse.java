package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record DueBookingsReportResponse(
            List<DueBookingDTO> bookings,
            Double grandTotalDue,
            Timestamp startDate,
            Timestamp endDate
    ) {}