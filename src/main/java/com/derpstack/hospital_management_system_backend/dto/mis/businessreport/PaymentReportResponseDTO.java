package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record PaymentReportResponseDTO(
    List<PaymentReportDTO> payments,
    Double grandTotal,
    Timestamp startDate,
    Timestamp endDate
) {}
