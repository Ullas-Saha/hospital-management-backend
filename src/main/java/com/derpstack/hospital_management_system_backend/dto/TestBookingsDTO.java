package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.TestBookingPayments;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import jakarta.persistence.ManyToOne;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestBookingsDTO {
    Integer id;
    String billId;
    String bookingId;
    CompanyUserMinimalInfoDTO associate;
    CompanyUserMinimalInfoDTO company;
    CompanyUserMinimalInfoDTO patient;
    Boolean orgProvidedService;
    String referredFrom;
    ReferredDoctorInfoDTO referredByPrimary;
    ReferredDoctorInfoDTO referredBySecondary;
    CompanyUserMinimalInfoDTO collector;
    String inHouseRemarks;
    String remarks;
    Double phlebotomistCharge;
    Timestamp bookedFor;
    String priority;
    CompanyUserMinimalInfoDTO servicePerformedBy;
    Boolean informReportVerbally;
    Boolean houseCollection;
    Boolean outsideCollection;
    String reportDeliverAt;
    Double receivedAmount;
    CompanyUserMinimalInfoDTO collectorPhlebo;
    Double totalAmount;
    Double discount;
    Double dueAmount;
    Double billTotal;
    List<TestBookingPaymentsDto> payments;
    Double testDiscountAmount;
    Double grossTotal;
    Double refundAmount;
    CompanyUserMinimalInfoDTO discountType;
    Double netTotal;
    Double refundedAmount;
    CompanyUsers refundedBy;
    Timestamp refundedAt;
    Boolean refunded;
    Timestamp createdAt;
    Timestamp updatedAt;

    public static TestBookingsDTO fromTestBookings(TestBookings testBookings, List<TestBookingPayments> testBookingPayments) {
        return TestBookingsDTO.builder()
                .id(testBookings.getId())
                .billId(testBookings.getBillId())
                .bookingId(testBookings.getBookingId())
                .associate(testBookings.getAssociate() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getAssociate().getName())
                        .id(testBookings.getAssociate().getId())
                        .build())
                .company(testBookings.getCompany() == null? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getCompany().getName())
                        .id(testBookings.getCompany().getId())
                        .build())
                .patient(testBookings.getPatient()==null? null :  CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getPatient().getName())
                        .id(testBookings.getPatient().getId())
                        .build())
                .refundAmount(testBookings.getRefundAmount())
                .refundedAmount(testBookings.getRefundedAmount())
                .refundedBy(testBookings.getRefundedBy() == null ? null : CompanyUsers.builder()
                        .name(testBookings.getRefundedBy().getName())
                        .id(testBookings.getRefundedBy().getId())
                        .build())
                .refundedAt(testBookings.getRefundedAt())
                .refunded(testBookings.getRefunded())
                .orgProvidedService(testBookings.getOrgProvidedService())
                .referredFrom(testBookings.getReferredFrom())
                .referredByPrimary(testBookings.getReferredByPrimary() == null ? null : ReferredDoctorInfoDTO.builder()
                        .name(testBookings.getReferredByPrimary().getCompanyUser().getName())
                        .id(testBookings.getReferredByPrimary().getId())
                        .position(testBookings.getReferredByPrimary().getPosition())
                        .build())
                .referredBySecondary(testBookings.getReferredBySecondary() == null ? null : ReferredDoctorInfoDTO.builder()
                        .name(testBookings.getReferredBySecondary().getCompanyUser().getName())
                        .id(testBookings.getReferredBySecondary().getId())
                        .position(testBookings.getReferredBySecondary().getPosition())
                        .build())
                .collector(testBookings.getCollector() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getCollector().getName())
                        .id(testBookings.getCollector().getId())
                        .build())
                .inHouseRemarks(testBookings.getInHouseRemarks())
                .remarks(testBookings.getRemarks())
                .phlebotomistCharge(testBookings.getPhlebotomistCharge())
                .bookedFor(testBookings.getBookedFor())
                .priority(testBookings.getPriority())
                .servicePerformedBy(testBookings.getServicePerformedBy() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getServicePerformedBy() == null ? null : testBookings.getServicePerformedBy().getName())
                        .id(testBookings.getServicePerformedBy() == null ? null : testBookings.getServicePerformedBy().getId())
                        .build())
                .informReportVerbally(testBookings.getInformReportVerbally())
                .houseCollection(testBookings.getHouseCollection())
                .outsideCollection(testBookings.getOutsideCollection())
                .reportDeliverAt(testBookings.getReportDeliverAt())
                .receivedAmount(testBookings.getReceivedAmount())
                .collectorPhlebo(testBookings.getCollectorPhlebo() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getCollectorPhlebo().getCompanyUser().getName())
                        .id(testBookings.getCollectorPhlebo().getId())
                        .build())
                .totalAmount(testBookings.getTotalAmount())
                .discount(testBookings.getDiscount())
                .dueAmount(testBookings.getDueAmount())
                .billTotal(testBookings.getBillTotal())
                .payments(testBookingPayments == null ? null : testBookingPayments.stream().map(TestBookingPaymentsDto::fromEntity).toList())
                .testDiscountAmount(testBookings.getTestDiscountAmount())
                .grossTotal(testBookings.getGrossTotal())
                .discountType(testBookings.getDiscountType() == null ? null : CompanyUserMinimalInfoDTO.builder()
                        .name(testBookings.getDiscountType().getName())
                        .id(testBookings.getDiscountType().getId())
                        .build())
                .netTotal(testBookings.getNetTotal())
                .createdAt(testBookings.getCreatedAt())
                .updatedAt(testBookings.getUpdatedAt())
                .build();
    }
}