// src/main/java/com/derpstack/hospital_management_system_backend/dto/mis/analytics/SingleDayMISAnalysisView.java
package com.derpstack.hospital_management_system_backend.aggregrate;

import java.sql.Date;

public interface SingleDayMISAnalysisView {
    Date getDatedFor();
    Double getRevenue();
}