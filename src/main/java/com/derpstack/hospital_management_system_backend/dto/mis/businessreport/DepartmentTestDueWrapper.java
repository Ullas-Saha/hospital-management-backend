package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.sql.Timestamp;
import java.util.List;

public record DepartmentTestDueWrapper(
    List<TestDueSummaryResponse> departments,
    Double totalDue,
    Timestamp startDate,
    Timestamp endDate
) {}