package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record PatientRefundSummaryDTO(
    String patientName,
    String regId,
    Double totalRefund,
    String enteredBy,
    Timestamp bookingDate
) {}
