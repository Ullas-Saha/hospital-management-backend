package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AssociateWithReferralInfoDTO {
    AssociateInfoDTO associate;
    List<ReferralInfoDTO> referral;

    public static AssociateWithReferralInfoDTO from(Associates associate, List<Referrals> referral) {
        return AssociateWithReferralInfoDTO.builder()
                .associate(AssociateInfoDTO.fromAssociate(associate))
                .referral(referral.stream().map(ReferralInfoDTO::fromReferrals).toList())
                .build();
    }
}
