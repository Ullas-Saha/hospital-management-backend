package com.derpstack.hospital_management_system_backend.mappers;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyRegistrationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserCreationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CompanyUsersMapper {
    CompanyUsers fromCompanyUserCreationRequest(CompanyUserCreationRequest companyUserCreationRequest);
    void updateCompanyUsers(@MappingTarget CompanyUsers oldCompanyUser, CompanyUsers newCompanyUser);
}
