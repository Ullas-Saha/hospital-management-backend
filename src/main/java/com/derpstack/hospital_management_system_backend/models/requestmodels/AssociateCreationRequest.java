package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.enums.AssociateType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AssociateCreationRequest {
    AssociateType associateProviderType;
    String name;
    String alternativeName;
    String address;
    String country;
    String state;
    String district;
    String cityOrVillage;
    String pincode;
    String mobileNo1;
    String mobileNo2;
    String emailId;
    String contactPerson1Name;
    String contactPerson1Phone;
    String contactPerson1Position;
    String contactPerson1Sex;
    String contactPerson1Religion;
    String contactPerson2Name;
    String contactPerson2Phone;
    String contactPerson2Position;
    String contactPerson2Sex;
    String contactPerson2Religion;
    Timestamp appointDate;
    String defaultReportDeliveryPlace;
    Boolean nameInBill;
    Boolean saleCredit;
    Boolean specialRateProvided;
    Double creditLimit;
    String creditLimitDuration;

    public static Associates toAssociate(AssociateCreationRequest request, Companies company) {
        return Associates.builder()
                .company(company)
                .associateProviderType(request.getAssociateProviderType())
                .name(request.getName())
                .alternativeName(request.getAlternativeName())
                .address(request.getAddress())
                .country(request.getCountry())
                .state(request.getState())
                .district(request.getDistrict())
                .cityOrVillage(request.getCityOrVillage())
                .pincode(request.getPincode())
                .mobileNo1(request.getMobileNo1())
                .mobileNo2(request.getMobileNo2())
                .emailId(request.getEmailId())
                .contactPerson1Name(request.getContactPerson1Name())
                .contactPerson1Phone(request.getContactPerson1Phone())
                .contactPerson1Position(request.getContactPerson1Position())
                .contactPerson1Sex(request.getContactPerson1Sex())
                .contactPerson1Religion(request.getContactPerson1Religion())
                .contactPerson2Name(request.getContactPerson2Name())
                .contactPerson2Phone(request.getContactPerson2Phone())
                .contactPerson2Position(request.getContactPerson2Position())
                .contactPerson2Sex(request.getContactPerson2Sex())
                .contactPerson2Religion(request.getContactPerson2Religion())
                .appointDate(request.getAppointDate())
                .defaultReportDeliveryPlace(request.getDefaultReportDeliveryPlace())
                .nameInBill(request.getNameInBill())
                .saleCredit(request.getSaleCredit())
                .specialRateProvided(request.getSpecialRateProvided())
                .active(true)
                .creditLimit(request.getCreditLimit())
                .creditLimitDuration(request.getCreditLimitDuration())
                .build();
    }

}