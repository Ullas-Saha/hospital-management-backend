package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class ServiceInfoReport {
    long totalTests;
    long totalActiveTests;
    long totalInactiveTests;
    long totalTestsWithCharges;
    long totalTestsWithoutCharges;
}
