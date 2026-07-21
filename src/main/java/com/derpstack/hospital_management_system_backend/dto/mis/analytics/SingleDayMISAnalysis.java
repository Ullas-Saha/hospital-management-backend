package com.derpstack.hospital_management_system_backend.dto.mis.analytics;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SingleDayMISAnalysis {
        Date datedFor;
        Double revenue;

        public SingleDayMISAnalysis(Date datedFor, Double revenue) {
                this.datedFor = datedFor;
                this.revenue = revenue;
        }
}
