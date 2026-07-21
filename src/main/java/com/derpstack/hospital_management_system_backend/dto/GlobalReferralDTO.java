package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.GlobalReferrals;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GlobalReferralDTO {
    Integer id;

    MarketExecType marketExecType;
    ReferralType referralType;
    Double value;

    public static GlobalReferralDTO from(GlobalReferrals request) {
        return GlobalReferralDTO.builder()
                .id(request.getId())
                .marketExecType(request.getMarketExecType())
                .referralType(request.getReferralType())
                .value(request.getValue())
                .build();
    }
}
