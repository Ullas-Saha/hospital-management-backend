package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReceptionAnalysisReport {
    Double totalRevenue;
    Double cash;
    Double card;
    Double online;
    Double due;
    long approvalPending;
    long approved;
    Double earningByRadiology;
    Double earningByPathology;
}
