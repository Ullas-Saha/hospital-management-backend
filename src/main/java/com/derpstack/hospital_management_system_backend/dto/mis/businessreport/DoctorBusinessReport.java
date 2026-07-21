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
public class DoctorBusinessReport {
    List<BusinessReportEntry> entries;
    String doctorName;
    Integer doctorId;
    BusinessTotal total;
    Timestamp startDate;
    Timestamp endDate;

    public static DoctorBusinessReport from(String doctorName, Integer doctorId,List<BusinessReportEntry> entries, BusinessTotal total, Timestamp startDate, Timestamp endDate) {
        total.setTotalRate(entries.stream().mapToDouble(BusinessReportEntry::getTotalRate).sum());
        total.setDiscount(entries.stream().mapToDouble(BusinessReportEntry::getDiscount).sum());
        return DoctorBusinessReport.builder()
                .doctorId(doctorId)
                .doctorName(doctorName)
                .entries(entries)
                .total(total)
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }
}
