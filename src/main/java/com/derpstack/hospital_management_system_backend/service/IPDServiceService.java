package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDService;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceChargeMappingWithAssociate;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceCreationRequest;
import lombok.NonNull;
import org.springframework.data.domain.Page;


public interface IPDServiceService {
    Page<IPDService> getAllIPDService(Companies company, Integer limit, Integer offset);
    IPDService createIPDService(IPDServiceCreationRequest request, @NonNull Integer categoryId);
    IPDService updateIPDService(IPDServiceCreationRequest request, @NonNull Integer categoryId, @NonNull Integer serviceId);
    void deleteIPDService(@NonNull Integer serviceId);

    Page<IPDServiceChargeMappingWithAssociate> getAllIPDServiceByAssociate(@NonNull Associates associate, Integer limit, Integer offset);
}
