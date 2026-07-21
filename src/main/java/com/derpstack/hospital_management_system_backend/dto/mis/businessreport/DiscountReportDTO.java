package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record DiscountReportDTO(
    List<DiscountGivenDTO> discounts,
    List<DailyDiscountTotalDTO> dailyTotals,
    Double grandTotal,
    Timestamp from,
    Timestamp to
) {}