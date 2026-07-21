package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.IPDBillingDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDBilling;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDBillingCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import lombok.NonNull;

import java.sql.Timestamp;
import java.util.Optional;

public interface IPDBillingService {

    PaginatedResponse<IPDBillingDTO> findByCriteria(@NonNull Companies company, Timestamp startDate, Timestamp endDate, Integer limit, Integer offset, Integer admissionId);
    IPDBilling findById(Integer id);
    Optional<IPDBilling> findByAdmissionId(Integer id);
    IPDBilling createBill(IPDBillingCreationRequest request, @NonNull Integer admissionId, Companies company);
    IPDBilling updateBill(IPDBillingCreationRequest request, @NonNull Integer admissionId);
    void deleteById(Integer id);


}
