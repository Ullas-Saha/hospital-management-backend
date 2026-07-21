package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record PaymentSummaryByUserDTO(
    String userName,
    Timestamp fromDate,
    Timestamp toDate,
    Double cashTotal,
    Double cardTotal,
    Double onlineTotal
) {}
