package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorWithReferralInfoDTO {
    DoctorInfoDTO doctor;
    List<ReferralInfoDTO> referral;

    public static DoctorWithReferralInfoDTO from(Doctors doctor, List<Referrals> referrals) {
        return DoctorWithReferralInfoDTO.builder()
                .doctor(DoctorInfoDTO.fromEntity(doctor, referrals))
                .referral(referrals.stream().map(ReferralInfoDTO::fromReferrals).toList())
                .build();
    }
}
