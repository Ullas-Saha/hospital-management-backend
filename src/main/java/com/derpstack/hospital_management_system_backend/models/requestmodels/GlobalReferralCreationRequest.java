package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;

public record GlobalReferralCreationRequest(
        MarketExecType marketExecType,
        ReferralType referralType,
        Double value
) {
}
