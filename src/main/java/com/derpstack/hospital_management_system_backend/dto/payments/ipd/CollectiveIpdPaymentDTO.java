package com.derpstack.hospital_management_system_backend.dto.payments.ipd;

import com.derpstack.hospital_management_system_backend.dto.IPDAdmissionDTO;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.IPDPayments;

import java.util.List;

public record CollectiveIpdPaymentDTO(
        IPDAdmissionDTO admission,
        List<IPDPaymentsDTO> payments
) {
    public static CollectiveIpdPaymentDTO from(
            IPDAdmission ipdAdmission,
            List<IPDPayments> payments
    ) {
        return new CollectiveIpdPaymentDTO(
                IPDAdmissionDTO.from(ipdAdmission),
                payments.stream().map(IPDPaymentsDTO::from).toList()
        );
    }
}
