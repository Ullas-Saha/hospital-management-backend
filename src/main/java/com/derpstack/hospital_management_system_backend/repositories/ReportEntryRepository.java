package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportEntryRepository extends JpaRepository<ReportEntries, Integer>, JpaSpecificationExecutor<ReportEntries> {
    @Query("""
            SELECT re FROM ReportEntries re
                LEFT JOIN CancelledTestBookingTests cts ON re.record = cts.testBooking AND re.test = cts.test
                WHERE re.record = ?1 AND re.test.serviceType = ?2 AND cts.test IS NULL
    """)
    List<ReportEntries> findReportEntriesByRecordAndTest_ServiceTypeAndTestNotInCancelledTests(TestBookings record, ServiceType testServiceType);
    @Query("""
            SELECT re FROM ReportEntries re
                LEFT JOIN CancelledTestBookingTests cts ON re.record = cts.testBooking AND re.test = cts.test
                WHERE re.record = ?1 AND re.test = ?2 AND cts.test IS NULL
""")
    List<ReportEntries> findReportEntriesByRecordAndTestRange_TestAndTestNotInCancelledTests(TestBookings record, Tests testRangeTest);

    @Query("""
            SELECT re FROM ReportEntries re
                LEFT JOIN CancelledTestBookingTests cts ON re.record = cts.testBooking AND re.test = cts.test
                WHERE re.record = ?1 AND cts.test IS NULL
""")
    List<ReportEntries> findReportEntriesByRecordAndTestNotInCancelledTests(TestBookings record);

    boolean existsByTestAndRecord(Tests test, TestBookings record);

    List<ReportEntries> findReportEntriesByRecord_PatientAndTestAndRecord_CompanyAndValueNotNull(Patients recordPatient, Tests test, Companies recordCompany);

    List<ReportEntries> findReportEntriesByRecordAndTestIdInAndActiveTrue(TestBookings record, List<Integer> testIds);

    List<ReportEntries> findByRecord(TestBookings record);
    List<ReportEntries> findByRecordAndTopMostParent(TestBookings record, Tests topMostParent);
}
