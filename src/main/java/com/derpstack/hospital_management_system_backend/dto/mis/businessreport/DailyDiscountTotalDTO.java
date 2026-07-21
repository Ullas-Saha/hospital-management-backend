package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.time.LocalDate;

public record DailyDiscountTotalDTO(
    LocalDate date,
    Double total
) {}