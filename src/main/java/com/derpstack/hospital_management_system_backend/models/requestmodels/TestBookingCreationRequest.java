package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Data
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class TestBookingCreationRequest {
    Boolean orgProvidedService;
    String referredFrom;
    Integer referredByPrimary;
    Integer referredBySecondary;
    String inHouseRemarks;
    String remarks;
    Timestamp bookedFor;
    String priority;
    Boolean informReportVerbally;
    Boolean houseCollection;
    Boolean outsideCollection;
    String reportDeliverAt;

    Double billTotal;
    Double testDiscountAmount;
    Double grossTotal;
    Integer discountTypeId;
    Double discount;
    Double netTotal;
    Double phlebotomistCharge;
    Double totalAmount;
    Double receivedAmount;
    Double dueAmount;
    Double refundAmount;
    List<TestBookingPaymentCreationRequest> paymentMode;

    Integer associateId;
    Integer collectorId;
    Integer collectorPhleboId;
    Integer servicePerformedBy;
}