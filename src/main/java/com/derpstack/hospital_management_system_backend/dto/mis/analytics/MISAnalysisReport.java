package com.derpstack.hospital_management_system_backend.dto.mis.analytics;

import com.derpstack.hospital_management_system_backend.aggregrate.SingleDayMISAnalysisView;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MISAnalysisReport {
        Double totalServiceRevenue;
        List<SingleDayMISAnalysisView> serviceDetails;
        Double totalDoctorRevenue;
        List<SingleDayMISAnalysisView> doctorDetails;

}
