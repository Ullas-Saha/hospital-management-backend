package com.derpstack.hospital_management_system_backend.mappers;

import com.derpstack.hospital_management_system_backend.entities.CompanyAdmins;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyAdminCreationRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CompanyAdminMapper {
    CompanyAdmins fromCompanyAdminCreationRequest(CompanyAdminCreationRequest companyAdminCreationRequest);
}
