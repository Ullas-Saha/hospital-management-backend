package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BusinessReport {
    List<BusinessReportEntry> entries;
    BusinessTotal total;
    Timestamp startDate;
    Timestamp endDate;

    public static BusinessReport from(List<BusinessReportEntry> entries, BusinessTotal total,Timestamp startDate,Timestamp endDate) {
        return BusinessReport.builder()
                .entries(entries)
                .total(total)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
