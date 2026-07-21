package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.sql.Timestamp;
import java.util.List;

public interface BookingRecordTestsRepository extends JpaRepository<BookingRecordTests, Integer>, JpaSpecificationExecutor<BookingRecordTests> {
    List<BookingRecordTests> findByRecord(TestBookings record);
    List<BookingRecordTests> findByRecordAndIdIn(TestBookings record, List<Integer> ids);
    List<BookingRecordTests> findByRecordAndReceivedByLab(TestBookings record, Boolean received);

    List<BookingRecordTests> findByRecordAndTest_Id(TestBookings record, Integer id);

    List<BookingRecordTests> findByRecordAndApproved(TestBookings record, Boolean approved);

    List<BookingRecordTests> findByRecordAndSampleCollectedAndReceivedByLab(TestBookings record, Boolean sampleCollected, Boolean receivedByLab);

    List<BookingRecordTests> findByRecordAndSampleCollectedAndReceivedByLabAndWorksheetGenerated(TestBookings record, Boolean sampleCollected, Boolean receivedByLab, Boolean worksheetGenerated);

    long countByRecord_IdInAndApprovedFalse(List<Integer> recordIds);

    long countByRecord_IdInAndApprovedTrue(List<Integer> recordIds);

    List<BookingRecordTests> findByRecord_CompanyAndSampleCollectedAtBetweenAndTest_Department_Parent_Name(Companies recordCompany, Timestamp sampleCollectedAtAfter, Timestamp sampleCollectedAtBefore, String testDepartmentParentName);

    List<BookingRecordTests> findByRecord_CompanyAndReceivedByLabAtBetweenAndTest_Department_Parent_Name(@NotNull Companies record_company, Timestamp receivedByLabAt, Timestamp receivedByLabAt2, String test_department_parent_name);

    List<BookingRecordTests> findByRecord_CompanyAndVerifiedAtBetweenAndTest_Department_Parent_Name(@NotNull Companies record_company, Timestamp verifiedAt, Timestamp verifiedAt2, String test_department_parent_name);

    List<BookingRecordTests> findByRecord_CompanyAndApprovedAtBetweenAndTest_Department_Parent_Name(@NotNull Companies record_company, Timestamp approvedAt, Timestamp approvedAt2, String test_department_parent_name);

    List<BookingRecordTests> findByRecord_CompanyAndEntryDoneAtBetweenAndTest_Department_Parent_Name(@NotNull Companies record_company, Timestamp entryDoneAt, Timestamp entryDoneAt2, String test_department_parent_name);

}