package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.aggregrate.*;
import com.derpstack.hospital_management_system_backend.dto.ReferralInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.mis.analytics.MISAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.BusinessReportService;
import com.derpstack.hospital_management_system_backend.specifications.ReferralsSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BusinessReportServiceImpl implements BusinessReportService {
    TestBookingsRepository testBookingsRepository;
    TestBookingPaymentsRepository testBookingPaymentsRepository;
    AppointmentsRepository appointmentsRepository;
    TestBookingTestsRepository testBookingTestsRepository;
    ReferralsRepository referralsRepository;

    @Override
    public MISAnalysisReport getMISAnalysisReport(Integer companyId, Timestamp startDate, Timestamp endDate) {
        List<SingleDayMISAnalysisView> dailyServiceAnalysis = testBookingsRepository.findDailyRevenueBetweenDates(companyId, startDate, endDate);

        List<SingleDayMISAnalysisView> sortedServiceAnalysis = dailyServiceAnalysis.stream()
                .sorted(Comparator.comparing(SingleDayMISAnalysisView::getDatedFor))
                .toList();

        Double totalServiceRevenue = sortedServiceAnalysis.stream()
                .mapToDouble(SingleDayMISAnalysisView::getRevenue)
                .sum();

        List<SingleDayMISAnalysisView> dailyDoctorAnalysis = appointmentsRepository.findDailyRevenueBetweenDates(companyId, startDate, endDate);

        List<SingleDayMISAnalysisView> sortedDoctorAnalysis = dailyDoctorAnalysis.stream()
                .sorted(Comparator.comparing(SingleDayMISAnalysisView::getDatedFor))
                .toList();

        Double totalDoctorRevenue = sortedDoctorAnalysis.stream()
                .mapToDouble(SingleDayMISAnalysisView::getRevenue)
                .sum();

        return new MISAnalysisReport(totalServiceRevenue, sortedServiceAnalysis, totalDoctorRevenue, sortedDoctorAnalysis);
    }

    @Override
    public BusinessSummaryReport getBusinessSummaryReport(Integer companyId, Timestamp startDate, Timestamp endDate) {
        Double totalEarning = testBookingsRepository.findTotalPaidBetween(companyId, startDate, endDate);
        Double totalDoctorEarning = getDoctorAppointmentReport(companyId, startDate, endDate)
                .getOverall()
                .getPaid();
        Double totalDue = getTestDueSummary(companyId, startDate, endDate).totalDue();
        Double totalPayments = getPaymentsBetweenDates(companyId, startDate, endDate).grandTotal();
        Double userPayments = getPaymentSummaryGroupedByUser(companyId, startDate, endDate).grandTotal();
        Double dues = getDueBookingsReport(companyId, startDate, endDate).grandTotalDue();
        Double totalRefunds = getRefundReport(companyId, startDate, endDate).grandTotal();
        Double totalDiscounts = getDiscountReport(companyId, startDate, endDate).grandTotal();
        return new BusinessSummaryReport(
                totalEarning,
                totalDoctorEarning,
                totalDue,
                totalPayments,
                userPayments,
                dues,
                totalRefunds,
                totalDiscounts,
                startDate,
                endDate
        );
    }

    @Override
    public BusinessTotal getBusinessTotal(Integer companyId, Integer testBookingId) {
        BookingAggregate bookingAgg = testBookingsRepository.calculateBookingAggregatesByBookingId(companyId, testBookingId);
        List<PaymentModeAggregate> payments = testBookingPaymentsRepository.findTotalByPaymentMode(testBookingId, PaymentType.REFUND);

        double byCash = 0, byCard = 0, byOnline = 0;
        for (PaymentModeAggregate p : payments) {
            log.info("Payment Mode: {}, Amount: {}", p.getPaymentMode(), p.getAmount());
            switch (p.getPaymentMode().toLowerCase()) {
                case "cash" -> byCash = p.getAmount();
                case "card" -> byCard = p.getAmount();
                case "online" -> byOnline = p.getAmount();
                default -> {}
            }
        }

        return BusinessTotal.builder()
                .grossTotal(bookingAgg.getGrossTotal())
                .discount(bookingAgg.getDiscountAmount())
                .netBill(bookingAgg.getNetTotal())
                .paid(bookingAgg.getReceivedAmount())
                .due(bookingAgg.getDueAmount())
                .byCash(byCash)
                .byCard(byCard)
                .byOnline(byOnline)
                .build();
    }

    @Override
    public BusinessTotal getBusinessTotalWithDoctor(Integer doctorId, Integer companyId) {
        BookingAggregate bookingAgg = testBookingsRepository.calculateBookingAggregatesForDoctor(companyId, doctorId);
        List<PaymentModeAggregate> payments = testBookingPaymentsRepository.findTotalByPaymentModeByDoctor(doctorId, PaymentType.REFUND);

        double byCash = 0, byCard = 0, byOnline = 0;
        for (PaymentModeAggregate p : payments) {
            switch (p.getPaymentMode().toLowerCase()) {
                case "cash" -> byCash = p.getAmount();
                case "card" -> byCard = p.getAmount();
                case "online" -> byOnline = p.getAmount();
                default -> {}
            }
        }

        return BusinessTotal.builder()
                .grossTotal(bookingAgg.getGrossTotal())
                .discount(bookingAgg.getDiscountAmount())
                .netBill(bookingAgg.getNetTotal())
                .paid(bookingAgg.getReceivedAmount())
                .due(bookingAgg.getDueAmount())
                .byCash(byCash)
                .byCard(byCard)
                .byOnline(byOnline)
                .build();
    }

    @Override
    public DoctorWiseReport getDoctorAppointmentReport(Integer companyId, Timestamp startDate, Timestamp endDate) {
        List<SingleDoctorWiseAppointmentSummary> summaries = appointmentsRepository.getDoctorWiseSummary(companyId, startDate, endDate);

        DoctorWiseAppointmentSummary total = summaries.stream().map(x ->
                DoctorWiseAppointmentSummary.builder()
                        .grossTotal(x.getGrossTotal())
                        .discount(x.getDiscount())
                        .netBill(x.getNetBill())
                        .due(x.getDue())
                        .paid(x.getPaid())
                        .build()
        ).reduce(
                DoctorWiseAppointmentSummary.builder()
                        .grossTotal(0.0)
                        .discount(0.0)
                        .netBill(0.0)
                        .due(0.0)
                        .paid(0.0)
                        .build(),
                (acc, curr) -> {
                    acc.setGrossTotal(acc.getGrossTotal() + curr.getGrossTotal());
                    acc.setDiscount(acc.getDiscount() + curr.getDiscount());
                    acc.setNetBill(acc.getNetBill() + curr.getNetBill());
                    acc.setDue(acc.getDue() + curr.getDue());
                    acc.setPaid(acc.getPaid() + curr.getPaid());
                    return acc;
                });

        return new DoctorWiseReport(summaries, total);
    }

    @Override
    public DepartmentTestDueWrapper getTestDueSummary(Integer companyId, Timestamp start, Timestamp end) {
        List<TestDueProjection> dues = testBookingTestsRepository.findTestDuesBetween(companyId, start, end);

        Map<String, Map<String, Double>> grouped = dues
                .stream()
                .filter(x -> x.getDepartment()!=null)
                .collect(Collectors.groupingBy(
                        x ->  {

                            Departments department = x.getDepartment();
                            while (department.getParent() != null) {
                                department = department.getParent();
                            }
                            return department.getName();
                        },
                        Collectors.groupingBy(
                                TestDueProjection::getTestName,
                                Collectors.summingDouble(x-> x.getDue() == null ? 0.0 : x.getDue())
                        )
                ));

        List<TestDueSummaryResponse> departmentSummaries = grouped.entrySet().stream()
                .map(deptEntry -> new TestDueSummaryResponse(
                        deptEntry.getKey(),
                        deptEntry.getValue().entrySet().stream()
                                .map(testEntry -> new TestDueInfo(testEntry.getKey(), testEntry.getValue()))
                                .toList()
                ))
                .toList();

        double grandTotalDue = dues.stream()
                .filter(x -> x.getDue() != null)
                .mapToDouble(TestDueProjection::getDue)
                .sum();

        return new DepartmentTestDueWrapper(departmentSummaries, grandTotalDue, start, end);
    }

    @Override
    public PaymentSummaryResponse getPaymentSummaryByCompany(Integer companyId, Timestamp start, Timestamp end) {
        List<PaymentModeTotalProjection> results = testBookingPaymentsRepository.findPaymentTotalsByCompany(companyId, start, end, PaymentType.REFUND);

        List<PaymentModeTotal> modes = results.stream()
                .map(r -> new PaymentModeTotal(r.getPaymentMode(), r.getTotalAmount()))
                .toList();

        double grandTotal = results.stream()
                .mapToDouble(PaymentModeTotalProjection::getTotalAmount)
                .sum();

        return new PaymentSummaryResponse(modes, grandTotal, start, end);
    }

    @Override
    public PaymentReportResponseDTO getPaymentsBetweenDates(Integer companyId, Timestamp from, Timestamp to) {
        List<PaymentReportDTO> payments =  testBookingPaymentsRepository.findPaymentsBetweenDates(companyId,from, to, PaymentType.REFUND);
        Double grandTotal = payments.stream()
                .mapToDouble(PaymentReportDTO::amount)
                .sum();
        return new PaymentReportResponseDTO(payments, grandTotal, from, to);
    }


    @Override
    public DueBookingsReportResponse getDueBookingsReport(Integer companyId, Timestamp from, Timestamp to) {
        var bookings = testBookingsRepository.findDueBookingsBetweenDates(companyId,from, to);
        var totalDue = testBookingsRepository.findTotalDueBetweenDates(companyId, from, to);
        return new DueBookingsReportResponse(bookings, totalDue != null ? totalDue : 0.0, from, to);
    }

    @Override
    public RefundReportResponseDTO getRefundReport(Integer companyId, Timestamp from, Timestamp to) {
        List<PatientRefundSummaryDTO> refunds = testBookingsRepository.findPaymentsWithPatientAndEnteredBy(companyId, from, to);
        Double grandTotal = refunds.stream().map(PatientRefundSummaryDTO::totalRefund).mapToDouble(x -> x != null ? x : 0.0).sum();
        return new RefundReportResponseDTO(refunds, grandTotal, from, to);
    }


    @Override
    public DiscountReportDTO getDiscountReport(Integer companyId, Timestamp start, Timestamp end) {
        List<TestBookings> bookings = testBookingsRepository.findBookingsWithDiscountsBetween(companyId, start, end);

        List<DiscountGivenDTO> discounts = new ArrayList<>();
        Map<LocalDate, Double> dailyTotalsMap = new HashMap<>();
        double grandTotal = 0.0;

        for (TestBookings b : bookings) {
            double discount = 0.0;

            if (b.getDiscPercentage() != null && b.getDiscPercentage() > 0) {
                discount = (b.getRate() != null ? b.getRate() : 0.0) * (b.getDiscPercentage() / 100.0);
            } else if (b.getDiscount() != null) {
                discount = b.getDiscount();
            }

            LocalDate date = b.getCreatedAt().toLocalDateTime().toLocalDate();
            dailyTotalsMap.merge(date, discount, Double::sum);
            grandTotal += discount;

            discounts.add(new DiscountGivenDTO(
                    b.getPatient().getName(),
                    discount,
                    b.getCreatedAt()
            ));
        }

        List<DailyDiscountTotalDTO> dailyTotals = dailyTotalsMap.entrySet().stream()
                .map(entry -> new DailyDiscountTotalDTO(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(DailyDiscountTotalDTO::date))
                .toList();

        return new DiscountReportDTO(discounts, dailyTotals, grandTotal, start, end);
    }

    @Override
    public PaymentSummaryResultDTO getPaymentSummaryGroupedByUser(Integer companyId, Timestamp start, Timestamp end) {
        List<TestBookingPayments> payments = testBookingPaymentsRepository.findAllBetweenDates(companyId,start, end, PaymentType.REFUND);

        Map<CompanyUsers, List<TestBookingPayments>> grouped = payments.stream()
                .filter(p -> p.getCollectedBy() != null)
                .collect(Collectors.groupingBy(TestBookingPayments::getCollectedBy));

        List<PaymentSummaryByUserDTO> summaries = new ArrayList<>();
        double totalCash = 0.0, totalCard = 0.0, totalOnline = 0.0;

        for (Map.Entry<CompanyUsers, List<TestBookingPayments>> entry : grouped.entrySet()) {
            CompanyUsers user = entry.getKey();
            List<TestBookingPayments> userPayments = entry.getValue();

            double userCash = 0.0, userCard = 0.0, userOnline = 0.0;

            for (TestBookingPayments payment : userPayments) {
                switch (payment.getPaymentMode().toLowerCase()) {
                    case "cash" -> userCash += payment.getAmount();
                    case "card" -> userCard += payment.getAmount();
                    case "online" -> userOnline += payment.getAmount();
                }
            }

            totalCash += userCash;
            totalCard += userCard;
            totalOnline += userOnline;

            summaries.add(new PaymentSummaryByUserDTO(
                    user.getName(), start, end, userCash, userCard, userOnline
            ));
        }

        double grandTotal = totalCash + totalCard + totalOnline;

        return new PaymentSummaryResultDTO(summaries, totalCash, totalCard, totalOnline, grandTotal, start, end);
    }

    @Override
    public PaginatedResponse<ReferralInfoDTO> getReferralReport(Integer associateId, Integer doctorId, Timestamp start, Timestamp end, Integer companyId, Integer offset, Integer limit) {
        Specification<Referrals> spec = ReferralsSpecification.filterByCriteria(associateId, doctorId, start, end, companyId);
        Page<Referrals> referrals = referralsRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by(Sort.Direction.DESC, "createdAt")));

        return new PaginatedResponse<>(
                referrals.getTotalPages(),
                referrals.getTotalElements(),
                referrals.getNumber(),
                referrals.getSize(),
                referrals.getContent().stream().map(ReferralInfoDTO::fromReferrals).toList()
        );
    }
}
