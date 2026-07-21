package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record IPDPaymentsCreationRequest(
    String paymentType,
    String paymentMode,
    Double paymentAmount,
    String txnId
) {}
