package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.PathologyAnalysisRecord;
import com.derpstack.hospital_management_system_backend.dto.ReceptionAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.BusinessTotal;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.repositories.BookingRecordTestsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingTestsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PathologyService {

    private final BookingRecordTestsRepository bookingRecordTestsRepository;
    private final TestBookingTestsRepository testBookingTestsRepository;

    public PathologyAnalysisRecord getPathologyAnalysisReport(Companies company, Timestamp start, Timestamp end) {
        return new PathologyAnalysisRecord(
                bookingRecordTestsRepository.findByRecord_CompanyAndSampleCollectedAtBetweenAndTest_Department_Parent_Name(company, start, end, "PATHOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndReceivedByLabAtBetweenAndTest_Department_Parent_Name(company, start, end, "PATHOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndEntryDoneAtBetweenAndTest_Department_Parent_Name(company, start, end, "PATHOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndVerifiedAtBetweenAndTest_Department_Parent_Name(company, start, end, "PATHOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndApprovedAtBetweenAndTest_Department_Parent_Name(company, start, end, "PATHOLOGY").size(),
                testBookingTestsRepository.findByTest_Department_Parent_NameAndTestBooking_CompanyAndCreatedAtBetween("PATHOLOGY",company, start, end).size()
        );
    }
}
