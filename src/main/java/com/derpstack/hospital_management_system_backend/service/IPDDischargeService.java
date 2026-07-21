package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDDischarge;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDDischargeCreationRequest;
import lombok.NonNull;

import java.util.List;

public interface IPDDischargeService {
    List<IPDDischarge> getAll(Companies company);

    IPDDischarge getById(@NonNull Integer admissionId);

    IPDDischarge createDischarge(IPDDischargeCreationRequest request, @NonNull Companies company, @NonNull Integer admissionId);

    IPDDischarge updateDischarge(IPDDischargeCreationRequest request, @NonNull Integer admissionId);


}
