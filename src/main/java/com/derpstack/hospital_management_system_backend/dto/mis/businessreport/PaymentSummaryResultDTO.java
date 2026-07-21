package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record PaymentSummaryResultDTO(
    List<PaymentSummaryByUserDTO> userSummaries,
    Double totalCash,
    Double totalCard,
    Double totalOnline,
    Double grandTotal,
    Timestamp startDate,
    Timestamp endDate
) {}
