package com.derpstack.hospital_management_system_backend.mappers;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyRegistrationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CompanyMapper {
    void updateCompany(@MappingTarget Companies oldCompany, Companies newCompany);

    public static Companies fromCompanyCreationRequest(CompanyRegistrationRequest request) {
        return Companies.builder()
                .name(request.getName())
                .gst(request.getGst())
                .licenseNo(request.getLicenseNo())
                .companyType(request.getCompanyType())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .modulesAllowed(request.getModulesAllowed())
                .website(request.getWebsite())
                .active(request.getActive())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .projectAmount(request.getProjectAmount())
                .subscriptionAmount(request.getSubscriptionAmount())
                .build();
    }
}
