package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record PaymentReportDTO(
    Double amount,
    Timestamp paymentDate,
    String name,
    String id
) {}
