package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.enums.IpType;
import com.derpstack.hospital_management_system_backend.enums.ReferralCalculationType;
import com.derpstack.hospital_management_system_backend.enums.ReferralModeType;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ReferralInfoDTO {
    Integer id;
    String email;
    Boolean referral;
    ReferralModeType referralMode;
    String nameInCheque;
    String panNo;
    String tdsField;
    Boolean tds;
    CompanyUserMinimalInfoDTO marketExec;
    CompanyUserMinimalInfoDTO doctor;
    CompanyUserMinimalInfoDTO associate;
    List<GlobalReferralDTO> globalReferrals;
    List<SelfReferralInfoDTO> selfReferrals;
    ReferralCalculationType calculationType;
    IpType ipType;

    public static ReferralInfoDTO fromReferrals(Referrals referrals) {
        return ReferralInfoDTO.builder()
                .id(referrals.getId())
                .referral(referrals.getReferral())
                .referralMode(referrals.getRefMode())
                .nameInCheque(referrals.getNameInCheque())
                .panNo(referrals.getPanNo())
                .tdsField(referrals.getTdsField())
                .tds(referrals.getTds())
                .marketExec(referrals.getMarketExec() == null ? null : CompanyUserMinimalInfoDTO.builder().id(referrals.getMarketExec().getId()).name(referrals.getMarketExec().getName()).build())
                .doctor(referrals.getDoctor() == null ? null : CompanyUserMinimalInfoDTO.builder().id(referrals.getDoctor().getId()).name(referrals.getDoctor().getCompanyUser().getName()).build())
                .associate(referrals.getAssociate() == null ? null : CompanyUserMinimalInfoDTO.builder().id(referrals.getAssociate().getId()).name(referrals.getAssociate().getName()).build())
                .ipType(referrals.getIpType())
                .globalReferrals(referrals.getGlobalReferrals().stream().map(GlobalReferralDTO::from).toList())
                .selfReferrals(referrals.getSelfReferrals().stream().map(SelfReferralInfoDTO::fromEntity).toList())
                .email(referrals.getCompany().getEmail())
                .calculationType(referrals.getCalculationType())
                .build();
    }
}