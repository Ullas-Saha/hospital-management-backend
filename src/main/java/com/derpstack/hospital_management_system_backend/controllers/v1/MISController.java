package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.aggregrate.ServiceInfoAggregate;
import com.derpstack.hospital_management_system_backend.dto.CompanyUserMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.GrossAndNetReffCalcOutput;
import com.derpstack.hospital_management_system_backend.dto.ReferralInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.mis.analytics.MISAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.*;
import com.derpstack.hospital_management_system_backend.dto.mis.referrals.ReferralReportPatientView;
import com.derpstack.hospital_management_system_backend.dto.mis.referrals.ReferralReportView;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.RegularUserType;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.BusinessReportService;
import com.derpstack.hospital_management_system_backend.service.ReferralService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/mis")
@RequiredArgsConstructor
@Tag(
        name = "MIS Related Endpoints",
        description = "Endpoints used get MIS data for various reports and analytics"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MISController {
    BusinessReportService businessReportService;
    TestBookingsRepository testBookingsRepository;
    CompanyUserRepository companyUserRepository;
    TestBookingPaymentsRepository testBookingPaymentsRepository;
    TestBookingTestsRepository testBookingTestsRepository;
    TestsRepository testsRepository;
    ReferralService referralService;

    @GetMapping("/analysis")
    @Tag(name = "MIS Analysis", description = "Get the daily revenue analysis for the company of the authenticated user")
    public ResponseEntity<MISAnalysisReport> getDailyRevenueAnalysis(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        MISAnalysisReport analysis = businessReportService.getMISAnalysisReport(companyUser.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/summary")
    @Tag(name = "Business Summary Report", description = "Get the business summary report for the company of the authenticated user")
    public ResponseEntity<BusinessSummaryReport> getBusinessSummaryReport(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant appointmentTimeAfter, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant appointmentTimeBefore) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        BusinessSummaryReport report = businessReportService.getBusinessSummaryReport(companyUser.getCompany().getId(), Timestamp.from(appointmentTimeAfter), Timestamp.from(appointmentTimeBefore));
        return ResponseEntity.ok(report);
    }

    @GetMapping("/report")
    @Tag(name = "Business Report Details", description = "Get the business report for the company of the authenticated user")
    public ResponseEntity<BusinessReport> getBusinessReport(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant appointmentTimeAfter, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant appointmentTimeBefore) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<BusinessTotal> businessTotal = new ArrayList<>();
        List<TestBookings> bookings = testBookingsRepository.findTestBookingsByCompanyAndCreatedAtBetween(companyUser.getCompany(), Timestamp.from(appointmentTimeAfter), Timestamp.from(appointmentTimeBefore));

        List<BusinessReportEntry> entries = bookings.stream().map(x -> {
            List<TestBookingPayments> payments = testBookingPaymentsRepository.findByTestBooking(x);
            businessTotal.add(businessReportService.getBusinessTotal(companyUser.getCompany().getId(), x.getId() ));
            List<PatientTestData> testData = testBookingTestsRepository.findTestBookingTestsByTestBooking(x).stream().map(PatientTestData::from).toList();
            return BusinessReportEntry.fromEntity(x, payments, testData);
        }).toList();

        Double totalCash = businessTotal.stream().mapToDouble(BusinessTotal::getByCash).sum();
        Double totalCard = businessTotal.stream().mapToDouble(BusinessTotal::getByCard).sum();
        Double totalOnline = businessTotal.stream().mapToDouble(BusinessTotal::getByOnline).sum();
        Double totalGross = businessTotal.stream().filter(x -> x.getGrossTotal() != null).mapToDouble(BusinessTotal::getGrossTotal).sum();
        Double totalDiscount = entries.stream().filter(x -> x.getDiscount() != null).mapToDouble(BusinessReportEntry::getDiscount).sum();
        Double totalRate = entries.stream().filter(x -> x.getTotalRate() != null).mapToDouble(BusinessReportEntry::getTotalRate).sum();
        Double totalNet = businessTotal.stream().filter(x -> x.getNetBill() != null).mapToDouble(BusinessTotal::getNetBill).sum();
        Double totalPaid = businessTotal.stream().filter(x -> x.getPaid() != null).mapToDouble(BusinessTotal::getPaid).sum();
        Double totalDue = businessTotal.stream().filter(x -> x.getDue() != null).mapToDouble(BusinessTotal::getDue).sum();
        BusinessTotal businessTotalSum = BusinessTotal.builder()
                .byCash(totalCash)
                .byCard(totalCard)
                .byOnline(totalOnline)
                .grossTotal(totalGross)
                .discount(totalDiscount)
                .netBill(totalNet)
                .paid(totalPaid)
                .due(totalDue)
                .totalRate(totalRate)
                .build();
        return ResponseEntity.ok(BusinessReport.from(entries, businessTotalSum, Timestamp.from(appointmentTimeAfter), Timestamp.from(appointmentTimeBefore)));
    }

    @GetMapping("/doctors")
    @Tag(name = "Doctor wise business report", description = "Get the appointment report for doctors in the company of the authenticated user")
    public ResponseEntity<?> getReferredDoctors(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant appointmentTimeAfter, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant appointmentTimeBefore) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        DoctorWiseReport report =  businessReportService.getDoctorAppointmentReport(user.getCompany().getId(), Timestamp.from(appointmentTimeAfter), Timestamp.from(appointmentTimeBefore));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/doctors/{doctorId}")
    @Tag(name = "Business Report Details", description = "Get the business report for the company of the authenticated user")
    public ResponseEntity<DoctorBusinessReport> getDoctorWiseReport(Authentication authentication, @PathVariable Integer doctorId) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        BusinessTotal businessTotal = businessReportService.getBusinessTotalWithDoctor(doctorId,companyUser.getCompany().getId());
        List<TestBookings> bookings = testBookingsRepository.findTestBookingsByCompany(companyUser.getCompany()).stream().filter(x -> x.getReferredByPrimary() != null && Objects.equals(x.getReferredByPrimary().getId(), doctorId)).toList();

        Timestamp startDate = bookings.stream().map(TestBookings::getCreatedAt).min(Timestamp::compareTo).orElse(null);
        Timestamp endDate = bookings.stream().map(TestBookings::getCreatedAt).max(Timestamp::compareTo).orElse(null);

        List<BusinessReportEntry> entries = bookings.stream().map(x -> {
            List<TestBookingPayments> payments = testBookingPaymentsRepository.findByTestBooking(x);
            List<PatientTestData> testData = testBookingTestsRepository.findTestBookingTestsByTestBooking(x).stream().map(PatientTestData::from).toList();
            return BusinessReportEntry.fromEntity(x, payments, testData);
        }).toList();

        return ResponseEntity.ok(DoctorBusinessReport.from(companyUser.getName(), doctorId, entries, businessTotal, startDate, endDate));
    }

    @GetMapping("/dept/due")
    @Tag(name = "Department wise due detail report", description = "Get the test due report for departments in the company of the authenticated user")
    public ResponseEntity<?> getDepartmentWiseDueReport(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        DepartmentTestDueWrapper report = businessReportService.getTestDueSummary(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/collections/summary")
    @Tag(name = "Collections summary report", description = "Get the payment summary report for the company of the authenticated user")
    public ResponseEntity<?> getCollectionsReport(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        PaymentSummaryResponse report = businessReportService.getPaymentSummaryByCompany(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/collections/users")
    @Tag(name = "Collection user report", description = "Get the payment user report for the company of the authenticated user")
    public ResponseEntity<?> getPaymentUsersReport(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        PaymentSummaryResultDTO report = businessReportService.getPaymentSummaryGroupedByUser(user.getCompany().getId(), Timestamp.from(startDate),Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/collections/payments")
    @Tag(name = "Collection detail report", description = "Get the payment details report for the company of the authenticated user")
    public ResponseEntity<?> getPaymentDetails(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        PaymentReportResponseDTO report = businessReportService.getPaymentsBetweenDates(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/collections/dues")
    @Tag(name = "Collection due report", description = "Get the payment due report for the company of the authenticated user")
    public ResponseEntity<?> getDueBookingsReport(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        DueBookingsReportResponse report = businessReportService.getDueBookingsReport(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/collections/refunds")
    @Tag(name = "Collection refund report", description = "Get the payment refunds report for the company of the authenticated user")
    public ResponseEntity<?> getRefundBookingsReport(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        RefundReportResponseDTO report = businessReportService.getRefundReport(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/discounts")
    @Tag(name = "Discount report", description = "Get the discount report for the company of the authenticated user")
    public ResponseEntity<?> getDiscountReport(Authentication authentication,  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        DiscountReportDTO report = businessReportService.getDiscountReport(user.getCompany().getId(), Timestamp.from(startDate), Timestamp.from(endDate));

        return ResponseEntity.ok(report);
    }

    @GetMapping("/services")
    @Tag(name="Services Info")
    public ResponseEntity<?> getCountOfAllServices(Authentication authentication) {
        CompanyUsers user  = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        ServiceInfoAggregate totalTests = testsRepository.getServiceInfoByCompany(user.getCompany().getId());

        return ResponseEntity.ok(totalTests);
    }

    @GetMapping("/referrals")
    @Tag(name = "Referral report", description = "Get the referral report for the company of the authenticated user")
    public ResponseEntity<?> getReferralReport(
            Authentication authentication,
            @RequestParam(required = false) Integer associateId,
            @RequestParam(required = false) Integer doctorId,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        PaginatedResponse<ReferralInfoDTO> report = businessReportService.getReferralReport(associateId, doctorId, Timestamp.from(startDate), Timestamp.from(endDate), user.getCompany().getId(), offset, limit);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/referrals/{userType}")
    @Tag(name = "Referral Types", description = "Get the referral types (Doctor/Associate) for the company of the authenticated user")
    public ResponseEntity<?> getReferralTypes(
            Authentication authentication,
            @PathVariable RegularUserType userType,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<TestBookings> bookings = switch (userType) {
            case DOCTOR -> testBookingsRepository.getReferredTestBookingsForDoctor(Timestamp.from(startDate), Timestamp.from(endDate), user.getCompany().getId(), PageRequest.of(offset, limit));
            case ASSOCIATE -> testBookingsRepository.getReferredTestBookingsForAssociate(Timestamp.from(startDate), Timestamp.from(endDate), user.getCompany().getId(), PageRequest.of(offset, limit));
            case MARKETING_EXECUTIVE -> throw new UnsupportedOperationException();
        };

        Map<CompanyUserMinimalInfoDTO, List<ReferralReportView>> views = new HashMap<>();

        Map<CompanyUserMinimalInfoDTO, List<TestBookings>> associatesTestBookingsMap = bookings.stream()
                .filter(x -> (userType == RegularUserType.ASSOCIATE && x.getCollector() != null) || (userType == RegularUserType.DOCTOR && x.getReferredByPrimary() != null))
                .collect(
                        Collectors.groupingBy(
                                x -> switch (userType) {
                                    case ASSOCIATE -> CompanyUserMinimalInfoDTO.fromAssociate(x.getCollector());
                                    case DOCTOR -> CompanyUserMinimalInfoDTO.fromCompanyUsers(x.getReferredByPrimary().getCompanyUser());
                                    case MARKETING_EXECUTIVE -> throw new UnsupportedOperationException();
                                }
                        )
                );

        for (CompanyUserMinimalInfoDTO associate : associatesTestBookingsMap.keySet()) {
            List<ReferralReportView> localViews = new ArrayList<>();
            for (TestBookings testBookings : associatesTestBookingsMap.get(associate)) {
                GrossAndNetReffCalcOutput outputs = referralService.calculateGrossNetReferralAmount(testBookings, userType);
                localViews.addAll(ReferralReportView.from(List.of(testBookings), userType, outputs.grossReff(), outputs.netReff()));
            }
            views.put(associate, localViews);
        }

        return ResponseEntity.ok(new PaginatedResponse<>(
                bookings.getTotalPages(),
                bookings.getTotalElements(),
                bookings.getNumber(),
                bookings.getSize(),
                views.values()
        ));
    }
}
