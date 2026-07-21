package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.IPDAdmissionServiceDTO;
import com.derpstack.hospital_management_system_backend.dto.IPDServiceMappingIdDTO;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDAdmissionServiceAdditionRequest;
import lombok.NonNull;

import java.util.List;

public interface IPDAdmissionServiceMappingService {
    IPDAdmissionServiceDTO findAllByAdmissionId(@NonNull Integer admission);
    IPDAdmissionServiceDTO addServicesToAdmission(@NonNull IPDAdmissionServiceAdditionRequest request, @NonNull Integer admissionId, @NonNull CompanyUsers users);
    void removeServiceFromAdmission(@NonNull Integer mappingId);
    List<IPDServiceMappingIdDTO<?>> changeAndRemoveServicesAccordingToAssociate(@NonNull Integer admissionId, @NonNull Integer associateId, Boolean draftMode);
}
