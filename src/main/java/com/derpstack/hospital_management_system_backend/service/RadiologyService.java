package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.PathologyAnalysisRecord;
import com.derpstack.hospital_management_system_backend.dto.RadiologyAnalysisRecord;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import com.derpstack.hospital_management_system_backend.repositories.BookingRecordTestsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingTestsRepository;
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
public class RadiologyService {

    private final BookingRecordTestsRepository bookingRecordTestsRepository;
    private final TestBookingTestsRepository testBookingTestsRepository;

    public RadiologyAnalysisRecord getRadiologyAnalysisReport(Companies company, Timestamp start, Timestamp end) {
        return new RadiologyAnalysisRecord(
                bookingRecordTestsRepository.findByRecord_CompanyAndEntryDoneAtBetweenAndTest_Department_Parent_Name(company, start, end, "RADIOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndVerifiedAtBetweenAndTest_Department_Parent_Name(company, start, end, "RADIOLOGY").size(),
                bookingRecordTestsRepository.findByRecord_CompanyAndApprovedAtBetweenAndTest_Department_Parent_Name(company, start, end, "RADIOLOGY").size(),
                testBookingTestsRepository.findByTest_Department_Parent_NameAndTestBooking_CompanyAndCreatedAtBetween("RADIOLOGY",company, start, end).size()
        );
    }
}
