package com.derpstack.hospital_management_system_backend.models.requestmodels;

import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

public record IPDBillingCreationRequest(
        Integer discountId,
        Double grossBill,
        Double itemDiscounts,
        Double subTotal,
        Double overAllDiscount,
        Double totalBeforeTax,
        Double taxAmount,
        Double netTotal,
        Double roundOff,
        Double totalPaid,
        Double totalDue,
        Double advance
) {
}
