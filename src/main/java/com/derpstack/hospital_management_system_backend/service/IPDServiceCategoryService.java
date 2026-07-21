package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceCategory;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDServiceCategoryCreationRequest;
import lombok.NonNull;

import java.util.List;


public interface IPDServiceCategoryService {
    List<IPDServiceCategory> getAllServiceCategory(Companies company);
    IPDServiceCategory createCategory(IPDServiceCategoryCreationRequest request,@NonNull Companies company);
    IPDServiceCategory updateCategory(IPDServiceCategoryCreationRequest request,@NonNull Integer categoryId);
    void deleteCategory(@NonNull Integer categoryId);

}
