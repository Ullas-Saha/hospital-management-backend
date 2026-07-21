package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.ReceptionAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.BusinessTotal;
import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReceptionService {
    TestBookingsRepository testBookingsRepository;
    BusinessReportService businessReportService;
    private final BookingRecordTestsRepository bookingRecordTestsRepository;
    private final TestBookingTestsRepository testBookingTestsRepository;

    public ReceptionAnalysisReport getReceptionAnalysisReport(Companies company, Timestamp start, Timestamp end) {
        List<TestBookings> bookings = testBookingsRepository.findTestBookingsByCreatedAtBetweenAndCompany(start, end, company);
        List<BusinessTotal> businessTotals = bookings.stream().map(x -> businessReportService.getBusinessTotal(company.getId(), x.getId())).toList();
        List<TestBookingTests> bookingTests = testBookingTestsRepository.findTestBookingTestsByTestBookingIn(bookings);
        List<TestBookings> radiologyTests = new ArrayList<>();
        List<TestBookings> pathologyTests = new ArrayList<>();
        for (TestBookingTests bookingTest : bookingTests) {
            if (bookingTest.getTest().getDepartment().getParent().getName().equals("RADIOLOGY") && radiologyTests.stream().filter(x -> bookingTest.getTestBooking().getId() == x.getId()).toList().isEmpty()) {
                radiologyTests.add(bookingTest.getTestBooking());
            } else if (bookingTest.getTest().getDepartment().getParent().getName().equals("PATHOLOGY") && pathologyTests.stream().filter(x -> bookingTest.getTestBooking().getId() == x.getId()).toList().isEmpty()) {
                pathologyTests.add(bookingTest.getTestBooking());
            }
        }
        return ReceptionAnalysisReport.builder()
                .totalRevenue(testBookingsRepository.findTotalPaidBetween(company.getId(), start, end))
                .cash(businessTotals.stream().filter(x -> x.getByCash() != null).mapToDouble(BusinessTotal::getByCash).sum())
                .card(businessTotals.stream().filter(x -> x.getByCard() != null).mapToDouble(BusinessTotal::getByCard).sum())
                .online(businessTotals.stream().filter(x -> x.getByOnline() != null).mapToDouble(BusinessTotal::getByOnline).sum())
                .due(businessTotals.stream().map(BusinessTotal::getDue).filter(Objects::nonNull).reduce(0.0, Double::sum))
                .approvalPending(bookingRecordTestsRepository.countByRecord_IdInAndApprovedFalse(bookings.stream().map(TestBookings::getId).toList()))
                .approved(bookingRecordTestsRepository.countByRecord_IdInAndApprovedTrue(bookings.stream().map(TestBookings::getId).toList()))
                .earningByPathology(pathologyTests.stream().map(TestBookings::getNetTotal).filter(Objects::nonNull).reduce(0.0, Double::sum))
                .earningByRadiology(radiologyTests.stream().map(TestBookings::getNetTotal).filter(Objects::nonNull).reduce(0.0, Double::sum))
                .build();
    }
}
