package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record RefundReportResponseDTO(
    List<PatientRefundSummaryDTO> payments,
    Double grandTotal,
    Timestamp from,
    Timestamp to
) {}
