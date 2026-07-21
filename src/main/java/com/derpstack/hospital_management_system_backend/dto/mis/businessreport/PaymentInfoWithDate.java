package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record PaymentInfoWithDate(
        String paymentMode,
        Timestamp paymentDate,
        Double amount
) { }
