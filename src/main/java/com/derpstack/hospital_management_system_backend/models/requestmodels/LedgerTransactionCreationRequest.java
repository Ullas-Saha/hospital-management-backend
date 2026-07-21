package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record LedgerTransactionCreationRequest(
        Integer groupId,
        Integer ledgerId,
        Double amount,
        String reason,
        String paidBy,
        String paymentMode,
        String transactionId
) { }
