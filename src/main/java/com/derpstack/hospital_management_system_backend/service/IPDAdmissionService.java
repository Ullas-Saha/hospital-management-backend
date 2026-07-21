package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.IPDAdmissionDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDAdmissionCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import lombok.NonNull;

import java.sql.Timestamp;

public interface IPDAdmissionService {
    PaginatedResponse<IPDAdmissionDTO> getAllAdmission(String mixedSearch, Boolean active, Boolean discharged, Timestamp startDate, Timestamp endDate, Companies company, Integer offset, Integer limit);

    IPDAdmission getById(@NonNull Integer admissionId);

    IPDAdmission registerAdmission(IPDAdmissionCreationRequest request, @NonNull Integer patientId, Companies company);

    IPDAdmission updateAdmission(IPDAdmissionCreationRequest request, @NonNull Integer admissionId);

    IPDAdmissionDTO getAdmissionById(@NonNull Integer admissionId);

}
