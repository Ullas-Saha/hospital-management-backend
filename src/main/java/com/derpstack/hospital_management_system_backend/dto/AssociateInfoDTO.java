package com.derpstack.hospital_management_system_backend.dto;
import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.enums.AssociateType;
import lombok.*;
import java.sql.Timestamp;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AssociateInfoDTO {
    Integer id;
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
    Boolean active;


    public static AssociateInfoDTO fromAssociate(Associates associate) {
        return AssociateInfoDTO.builder()
                .id(associate.getId())
                .associateProviderType(associate.getAssociateProviderType())
                .name(associate.getName())
                .alternativeName(associate.getAlternativeName())
                .address(associate.getAddress())
                .country(associate.getCountry())
                .state(associate.getState())
                .district(associate.getDistrict())
                .cityOrVillage(associate.getCityOrVillage())
                .pincode(associate.getPincode())
                .mobileNo1(associate.getMobileNo1())
                .mobileNo2(associate.getMobileNo2())
                .emailId(associate.getEmailId())
                .contactPerson1Name(associate.getContactPerson1Name())
                .contactPerson1Phone(associate.getContactPerson1Phone())
                .contactPerson1Position(associate.getContactPerson1Position())
                .contactPerson1Sex(associate.getContactPerson1Sex())
                .contactPerson1Religion(associate.getContactPerson1Religion())
                .contactPerson2Name(associate.getContactPerson2Name())
                .contactPerson2Phone(associate.getContactPerson2Phone())
                .contactPerson2Position(associate.getContactPerson2Position())
                .contactPerson2Sex(associate.getContactPerson2Sex())
                .contactPerson2Religion(associate.getContactPerson2Religion())
                .appointDate(associate.getAppointDate())
                .defaultReportDeliveryPlace(associate.getDefaultReportDeliveryPlace())
                .nameInBill(associate.getNameInBill())
                .saleCredit(associate.getSaleCredit())
                .specialRateProvided(associate.getSpecialRateProvided())
                .active(associate.getActive())
                .creditLimit(associate.getCreditLimit())
                .creditLimitDuration(associate.getCreditLimitDuration())
                .build();
    }
}
