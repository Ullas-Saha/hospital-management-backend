package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import java.util.List;

public record TestDueSummaryResponse(
    String departmentName,
    List<TestDueInfo> tests
) {}