package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record PaymentSummaryResponse(
    List<PaymentModeTotal> modes,
    Double totalAmount,
    Timestamp startDate,
    Timestamp endDate
) {}