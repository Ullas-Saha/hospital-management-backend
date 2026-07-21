package com.derpstack.hospital_management_system_backend.dto;

import java.sql.Timestamp;

public record IPDBillingDTO(
        Integer id,
        String generatedBillId,
        IPDAdmissionDTO admission,
        DiscountInfoDTO discount,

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
        Double advance,
        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static IPDBillingDTO fromEntity(com.derpstack.hospital_management_system_backend.entities.IPDBilling entity) {
        return new IPDBillingDTO(
                entity.getId(),
                entity.getGeneratedBillId(),
                IPDAdmissionDTO.from(entity.getIpdAdmission()),
                DiscountInfoDTO.fromDiscounts(entity.getDiscounts()),
                entity.getGrossBill(),
                entity.getItemDiscounts(),
                entity.getSubTotal(),
                entity.getOverAllDiscount(),
                entity.getTotalBeforeTax(),
                entity.getTaxAmount(),
                entity.getNetTotal(),
                entity.getRoundOff(),
                entity.getTotalPaid(),
                entity.getTotalDue(),
                entity.getAdvance(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
