package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceChargeMappingWithAssociate;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceChargeMappingWithAssociateCreationRequest;
import lombok.NonNull;

import java.util.List;

public interface IPDServiceChargeMappingWithAssociateService {
    List<IPDServiceChargeMappingWithAssociate> getIPDServiceCharges(Companies company,@NonNull Integer serviceId);
    IPDServiceChargeMappingWithAssociate createIPDServiceCharge(IPDServiceChargeMappingWithAssociateCreationRequest request, @NonNull Integer serviceId,@NonNull Integer associateId);
    IPDServiceChargeMappingWithAssociate updateIPDServiceCharge(IPDServiceChargeMappingWithAssociateCreationRequest request,@NonNull Integer chargeId,@NonNull Integer associateId);
    void deleteIPDServiceCharge(@NonNull Integer chargeId);
    List<IPDServiceChargeMappingWithAssociate> getAllByAssociate(@NonNull Integer associateId, @NonNull Integer offset, @NonNull Integer limit);
}
