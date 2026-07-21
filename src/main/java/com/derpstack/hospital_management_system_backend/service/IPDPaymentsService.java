package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.payments.ipd.CollectiveIpdPaymentDTO;
import com.derpstack.hospital_management_system_backend.dto.payments.ipd.IPDPaymentsDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDPaymentsCreationRequest;

public interface IPDPaymentsService {
    CollectiveIpdPaymentDTO getCollectivePaymentsByAdmissionId(Integer admissionId);
    IPDPaymentsDTO addPaymentsToAdmission(Integer admissionId, Companies company, IPDPaymentsCreationRequest request);
}
