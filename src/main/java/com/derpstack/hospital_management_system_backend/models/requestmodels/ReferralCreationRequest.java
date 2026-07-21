package com.derpstack.hospital_management_system_backend.models.requestmodels;
import com.derpstack.hospital_management_system_backend.enums.IpType;
import com.derpstack.hospital_management_system_backend.enums.ReferralCalculationType;
import com.derpstack.hospital_management_system_backend.enums.ReferralModeType;
import lombok.Getter;

@Getter
public class ReferralCreationRequest {
    Boolean referral;
    String referralType;
    Double referralValue;
    ReferralModeType refMode;
    String nameInCheque;
    String panNo;
    String tdsField;
    Boolean tds;
    IpType ipType;
    Integer marketingExecId;
    ReferralCalculationType calculationType;
}
