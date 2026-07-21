package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDService;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceChargeMappingWithAssociate;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceChargeMappingWithAssociateCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.AssociatesRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceCategoryRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceChargeMappingWithAssociateRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceRepository;
import com.derpstack.hospital_management_system_backend.service.IPDServiceChargeMappingWithAssociateService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDServiceChargeMappingWithAssociateImpl implements IPDServiceChargeMappingWithAssociateService {

    IPDServiceChargeMappingWithAssociateRepository ipdChargeRepository;
    IPDServiceRepository ipdServiceRepository;
    IPDServiceCategoryRepository ipdServiceCategoryRepository;
    AssociatesRepository associatesRepository;

    @Override
    public List<IPDServiceChargeMappingWithAssociate> getIPDServiceCharges(Companies company, @NonNull Integer serviceId) {
        IPDService ipdService = ipdServiceRepository.findById(serviceId).orElseThrow();

        return ipdChargeRepository.findAllByService_Category_CompanyAndService(company, ipdService);
    }

    @Override
    public IPDServiceChargeMappingWithAssociate createIPDServiceCharge(IPDServiceChargeMappingWithAssociateCreationRequest request, @NonNull Integer serviceId, @NonNull Integer associateId) {
        Associates associates = associatesRepository.findById(associateId).orElseThrow();
        IPDService ipdService = ipdServiceRepository.findById(serviceId).orElseThrow();

        IPDServiceChargeMappingWithAssociate ipdServiceChargeMappingWithAssociate = IPDServiceChargeMappingWithAssociate.builder()
                .associate(associates)
                .service(ipdService)
                .amount(request.amount())
                .chargeBasedOn(request.chargeBasedOn())
                .chargeType(request.chargeType())
                .build();


        return ipdChargeRepository.save(ipdServiceChargeMappingWithAssociate);
    }

    @Override
    public IPDServiceChargeMappingWithAssociate updateIPDServiceCharge(IPDServiceChargeMappingWithAssociateCreationRequest request, @NonNull Integer chargeId, @NonNull Integer associateId) {

        IPDServiceChargeMappingWithAssociate ipdServiceChargeMappingWithAssociate = ipdChargeRepository.findById(chargeId).orElseThrow();
        Associates associates = associatesRepository.findById(associateId).orElseThrow();

        if (request.amount() != null) ipdServiceChargeMappingWithAssociate.setAmount(request.amount());
        if (request.chargeBasedOn() != null)
            ipdServiceChargeMappingWithAssociate.setChargeBasedOn(request.chargeBasedOn());
        if (request.chargeType() != null) ipdServiceChargeMappingWithAssociate.setChargeType(request.chargeType());

        ipdServiceChargeMappingWithAssociate.setAssociate(associates);

        return ipdChargeRepository.save(ipdServiceChargeMappingWithAssociate);
    }

    @Override
    public void deleteIPDServiceCharge(@NonNull Integer chargeId) {
        IPDServiceChargeMappingWithAssociate ipdServiceChargeMappingWithAssociate = ipdChargeRepository.findById(chargeId).orElseThrow();
        ipdChargeRepository.delete(ipdServiceChargeMappingWithAssociate);
    }

    @Override
    public List<IPDServiceChargeMappingWithAssociate> getAllByAssociate(@NonNull Integer associateId, @NonNull Integer offset, @NonNull Integer limit) {
        Associates associates = associatesRepository.findById(associateId).orElseThrow();
        return ipdChargeRepository.findAllByAssociate(associates, null).getContent();
    }
}
