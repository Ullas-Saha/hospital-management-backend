package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportParameterEntriesRepository extends JpaRepository<ReportParameterEntries, Integer> {
    List<ReportParameterEntries> findByRecordAndParentTest_ServiceType(TestBookings record, ServiceType serviceType);
    List<ReportParameterEntries> findReportParameterEntriesByRecord(TestBookings record);
    List<ReportParameterEntries> findReportParameterEntriesByRecordAndParameter(TestBookings record, Parameters parameter);
}
