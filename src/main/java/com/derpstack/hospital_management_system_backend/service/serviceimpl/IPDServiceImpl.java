package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceCategoryRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceChargeMappingWithAssociateRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceRepository;
import com.derpstack.hospital_management_system_backend.service.IPDServiceService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDServiceImpl implements IPDServiceService {

    IPDServiceCategoryRepository ipdServiceCategoryRepository;
    IPDServiceRepository ipdServiceRepository;
    IPDServiceChargeMappingWithAssociateRepository ipdServiceChargeMappingWithAssociateRepository;

    @Override
    public Page<IPDService> getAllIPDService(Companies company, Integer limit, Integer offset) {
        return ipdServiceRepository.findAllByCategory_Company(company, PageRequest.of(offset, limit, Sort.by("name").ascending()));
    }

    @Override
    public IPDService createIPDService(IPDServiceCreationRequest request, @NonNull Integer categoryId) {
        IPDServiceCategory ipdServiceCategory = ipdServiceCategoryRepository.findById(categoryId).orElseThrow();

        IPDService ipdService = IPDService.builder()
                .category(ipdServiceCategory)
                .name(request.name())
                .build();

        return ipdServiceRepository.save(ipdService);
    }

    @Override
    public IPDService updateIPDService(IPDServiceCreationRequest request, @NonNull Integer categoryId, @NonNull Integer serviceId) {
        IPDServiceCategory ipdServiceCategory = ipdServiceCategoryRepository.findById(categoryId).orElseThrow();
        IPDService ipdService = ipdServiceRepository.findById(serviceId).orElseThrow();

        if(request.name()!=null) ipdService.setName(request.name());
        ipdService.setCategory(ipdServiceCategory);


        return ipdServiceRepository.save(ipdService);
    }

    @Override
    public void deleteIPDService(@NonNull Integer serviceId) {
        IPDService ipdService = ipdServiceRepository.findById(serviceId).orElseThrow();
        ipdServiceRepository.delete(ipdService);
    }

    @Override
    public Page<IPDServiceChargeMappingWithAssociate> getAllIPDServiceByAssociate(@NonNull Associates associate, Integer limit, Integer offset) {
        return  ipdServiceChargeMappingWithAssociateRepository.findAllByAssociate(associate, PageRequest.of(offset, limit, Sort.by("service.name").ascending()));
    }
}
