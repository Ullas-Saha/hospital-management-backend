package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceCategory;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceCategoryCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.IPDServiceCategoryRepository;
import com.derpstack.hospital_management_system_backend.service.IPDServiceCategoryService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDServiceCategoryImpl implements IPDServiceCategoryService {

    IPDServiceCategoryRepository ipdServiceCategoryRepository;

    @Override
    public List<IPDServiceCategory> getAllServiceCategory(Companies company) {
        return ipdServiceCategoryRepository.findAllByCompany(company);
    }

    @Override
    public IPDServiceCategory createCategory(IPDServiceCategoryCreationRequest request, @NonNull Companies company) {
        IPDServiceCategory ipdServiceCategory = IPDServiceCategory.builder()
                .company(company)
                .name(request.name())
                .build();
        return ipdServiceCategoryRepository.save(ipdServiceCategory);
    }

    @Override
    public IPDServiceCategory updateCategory(IPDServiceCategoryCreationRequest request, @NonNull Integer categoryId) {
        IPDServiceCategory existCategory = ipdServiceCategoryRepository.findById(categoryId).orElseThrow();

        if (request.name() != null) existCategory.setName(request.name());

        return ipdServiceCategoryRepository.save(existCategory);
    }

    @Override
    public void deleteCategory(@NonNull Integer categoryId) {
        IPDServiceCategory existCategory = ipdServiceCategoryRepository.findById(categoryId).orElseThrow();

        ipdServiceCategoryRepository.delete(existCategory);
    }
}
