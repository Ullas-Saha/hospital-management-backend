package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;

public record DiscountGivenDTO(
    String patientName,
    Double calculatedDiscount,
    Timestamp givenAt
) {}
