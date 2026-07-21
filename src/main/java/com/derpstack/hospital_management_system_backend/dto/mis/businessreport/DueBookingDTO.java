package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record DueBookingDTO(
    String bookingId,
    String billId,
    Timestamp createdAt,
    Double dueAmount,
    String patientName,
    String refDoc,
    String refAssociate
) {}
