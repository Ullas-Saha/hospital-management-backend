package com.derpstack.hospital_management_system_backend.dto.payments.ipd;

import com.derpstack.hospital_management_system_backend.dto.IPDBillingDTO;
import com.derpstack.hospital_management_system_backend.entities.IPDPayments;
import java.sql.Timestamp;

public record IPDPaymentsDTO(
    Integer id,
    String generatedPaymentId,
    String paymentType,
    String paymentMode,
    Double paymentAmount,
    String txnId,
    Timestamp createdAt,
    Timestamp updatedAt
) {
    public static IPDPaymentsDTO from(IPDPayments entity) {
        return new IPDPaymentsDTO(
            entity.getId(),
            entity.getGeneratedPaymentId(),
            entity.getPaymentType(),
            entity.getPaymentMode(),
            entity.getPaymentAmount(),
            entity.getTxnId(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}
