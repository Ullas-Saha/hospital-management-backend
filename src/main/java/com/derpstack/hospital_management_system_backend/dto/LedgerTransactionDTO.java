package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.LedgerTransactions;

import java.sql.Timestamp;

public record LedgerTransactionDTO(
        Integer id,
        LedgerGroupDTO group,
        LedgerInfoDTO ledger,
        Double amount,
        String reason,
        CompanyUserMinimalInfoDTO paidBy,
        CompanyInfoDTO company,
        String paymentMode,
        String transactionId,
        Timestamp createdAt
) {
    public static LedgerTransactionDTO from(
            LedgerTransactions transaction
    ) {
        return new LedgerTransactionDTO(
                transaction.getId(),
                LedgerGroupDTO.from(transaction.getLedgerGroup()),
                LedgerInfoDTO.from(transaction.getLedger()),
                transaction.getAmount(),
                transaction.getReason(),
                CompanyUserMinimalInfoDTO.fromCompanyUsers(transaction.getPaidBy()),
                CompanyInfoDTO.from(transaction.getCompany()),
                transaction.getPaymentMode(),
                transaction.getTransactionID(),
                transaction.getCreatedAt()
        );
    }
}
