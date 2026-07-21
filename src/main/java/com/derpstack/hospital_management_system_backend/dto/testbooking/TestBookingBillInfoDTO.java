package com.derpstack.hospital_management_system_backend.dto.testbooking;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingBillInfoDTO {
    Integer id;
    String companyName;
    String name;
    String initial;
    String bookingId;
    String billId;
    String regId; // Not available
    String phone;
    String dob;
    Integer age;
    Integer month;
    Integer day;
    String gender;
    String address;
    List<TestBookingPaymentsDto> paymentMode;
    Integer opdId; // Will generate later on, send TestBooking id for now
    Integer billNo;
    Timestamp date;
    CompanyUserMinimalInfoDTO servicePerformedBy;
    CompanyUserMinimalInfoDTO bookedBy;
    ReferredDoctorInfoDTO primaryReferredDoctor;
    ReferredDoctorInfoDTO secondaryReferredDoctor;
    CompanyUserMinimalInfoDTO collector;
    CompanyUserMinimalInfoDTO phlebotomist;
    CompanyUserMinimalInfoDTO associate;
    List<TestBookingTestBillInfoDTO> tests;
    List<TestBookingTestBillInfoDTO> packages;
    List<InstructionInfoDTO> instructions;
    List<CancelledTestBookingTestsDTO> cancelledTests;
    Double billTotal;
    Double testDiscount;
    Double grossTotal;
    Double discount;
    CompanyUserMinimalInfoDTO discountType;
    Double netAmount;
    Double phelobotomistCharge;
    Double totalAmount;
    Double refundAmount;
    Double amountPaid;
    Double due;
    AssociateChargeDTO associateCharge;
    Double refundedAmount;
    CompanyUserMinimalInfoDTO refundedBy;
    Timestamp refundedAt;
    Boolean refunded;
    String priority;
    String referredFrom;
    String inHouseRemarks;
    String remarks;
    String reportDeliverAt;
    Boolean informReportVerbally;
    Boolean houseCollection;
    Boolean outsideCollection;
    Boolean orgProvidedService;
    String corporateCode;

    public static TestBookingBillInfoDTO from(TestBookings testBookings, List<TestBookingTests> tests, List<TestBookingPackages> packages, List<InstructionInfoDTO> instructionInfoDTOS, List<TestBookingPayments> payments, AssociateChargeDTO associateChargeDTO, List<CancelledTestBookingTests> cancelledBookingTests, String corporateCode) {
        return TestBookingBillInfoDTO.builder()
                .id(testBookings.getId())
                .companyName(testBookings.getCompany().getName())
                .bookingId(testBookings.getBookingId())
                .initial(testBookings.getPatient().getInitial().getInitial())
                .billId(testBookings.getBillId())
                .name(testBookings.getPatient().getName())
                .bookedBy(testBookings.getBookedBy() == null ? null : CompanyUserMinimalInfoDTO.builder().name(testBookings.getBookedBy().getName()).id(testBookings.getBookedBy().getId()).build())
                .regId(testBookings.getPatient().getRegId())
                .paymentMode(payments.stream().map(TestBookingPaymentsDto::fromEntity).toList())
                .phone(testBookings.getPatient().getPhone())
                .dob(testBookings.getPatient().getDob())
                .gender(testBookings.getPatient().getGender())
                .age(testBookings.getPatient().getAge())
                .month(testBookings.getPatient().getMonth())
                .day(testBookings.getPatient().getDay())
                .address(testBookings.getPatient().getAddress())
                .opdId(testBookings.getId())
                .corporateCode(corporateCode)
                .billNo(null)
                .date(testBookings.getCreatedAt())
                .primaryReferredDoctor(testBookings.getReferredByPrimary() == null ? null : ReferredDoctorInfoDTO.builder().name(testBookings.getReferredByPrimary().getCompanyUser().getName()).position(testBookings.getReferredByPrimary().getPosition()).id(testBookings.getReferredByPrimary().getId()).build())
                .secondaryReferredDoctor(testBookings.getReferredBySecondary() == null ? null : ReferredDoctorInfoDTO.builder().name(testBookings.getReferredBySecondary().getCompanyUser().getName()).position(testBookings.getReferredBySecondary().getPosition()).id(testBookings.getReferredBySecondary().getId()).build())
                .collector(testBookings.getCollector() == null ? null : CompanyUserMinimalInfoDTO.builder().name(testBookings.getCollector().getName()).id(testBookings.getCollector().getId()).build())
                .phlebotomist(testBookings.getCollectorPhlebo() == null ? null : CompanyUserMinimalInfoDTO.builder().name(testBookings.getCollectorPhlebo().getCompanyUser().getName()).id(testBookings.getCollectorPhlebo().getId()).build())
                .associate(testBookings.getAssociate() == null ? null : CompanyUserMinimalInfoDTO.builder().name(testBookings.getAssociate().getName()).id(testBookings.getAssociate().getId()).build())
                .tests(tests.stream().map(TestBookingTestBillInfoDTO::from).toList())
                .packages(packages.stream().map(TestBookingTestBillInfoDTO::from).toList())
                .instructions(instructionInfoDTOS)
                .billTotal(testBookings.getBillTotal())
                .testDiscount(testBookings.getTestDiscountAmount())
                .grossTotal(testBookings.getGrossTotal())
                .discount(testBookings.getDiscount())
                .discountType(testBookings.getDiscountType() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getDiscountType().getName())
                        .id(testBookings.getDiscountType().getId())
                        .build())
                .netAmount(testBookings.getNetTotal())
                .phelobotomistCharge(testBookings.getPhlebotomistCharge())
                .totalAmount(testBookings.getTotalAmount())
                .amountPaid(testBookings.getReceivedAmount())
                .due(testBookings.getDueAmount())
                .associateCharge(associateChargeDTO)
                .refundAmount(testBookings.getRefundAmount())
                .cancelledTests(cancelledBookingTests.stream().map(CancelledTestBookingTestsDTO::fromEntity).toList())
                .refundedAmount(testBookings.getRefundedAmount())
                .refundedBy(CompanyUserMinimalInfoDTO.fromCompanyUsers(testBookings.getRefundedBy()))
                .refundedAt(testBookings.getRefundedAt())
                .refunded(testBookings.getRefunded())
                .priority(testBookings.getPriority())
                .servicePerformedBy(testBookings.getServicePerformedBy() == null ? null : CompanyUserMinimalInfoDTO.builder().id(testBookings.getServicePerformedBy().getId()).email(testBookings.getServicePerformedBy().getUserPass().getEmail()).name(testBookings.getServicePerformedBy().getName()).build())
                .referredFrom(testBookings.getReferredFrom())
                .inHouseRemarks(testBookings.getInHouseRemarks())
                .remarks(testBookings.getRemarks())
                .reportDeliverAt(testBookings.getReportDeliverAt())
                .informReportVerbally(testBookings.getInformReportVerbally())
                .houseCollection(testBookings.getHouseCollection())
                .outsideCollection(testBookings.getOutsideCollection())
                .orgProvidedService(testBookings.getOrgProvidedService())
                .build();
    }
}
