package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record BusinessSummaryReport (
    Double totalEarnings,
    Double totalDoctorEarnings,
    Double totalDue,
    Double totalPayments,
    Double userPayments,
    Double dues,
    Double totalRefunds,
    Double totalDiscounts,
    Timestamp startDate,
    Timestamp endDate
){}
