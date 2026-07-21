package com.derpstack.hospital_management_system_backend.dto.mis.referrals;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.enums.RegularUserType;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record ReferralReportView(
        CompanyUserMinimalInfoDTO associate,
        List<ReferralReportPatientView> patient
) {
    public static List<ReferralReportView> from(List<TestBookings> bookings, RegularUserType userType, Double grossReff, Double netReff) {
        Map<CompanyUserMinimalInfoDTO, List<ReferralReportPatientView>> groupedBy = bookings.stream()
                .filter(booking -> booking.getCollector() != null)
                .collect(
                        Collectors.groupingBy(
                                x -> switch (userType) {
                                   case ASSOCIATE -> CompanyUserMinimalInfoDTO.builder()
                                           .id(x.getCollector().getId())
                                           .name(x.getCollector().getName())
                                           .email(x.getCollector().getEmailId()).build();
                                   case DOCTOR -> CompanyUserMinimalInfoDTO.fromCompanyUsers(x.getReferredByPrimary().getCompanyUser());
                                   case MARKETING_EXECUTIVE -> throw new UnsupportedOperationException();
                               },
                                Collectors.mapping(x -> ReferralReportPatientView.from(x, grossReff, netReff), Collectors.toList())
                        )
                );

        return groupedBy.entrySet().stream()
                .map(entry -> new ReferralReportView(
                        entry.getKey(),
                        entry.getValue()
                ))
                .collect(Collectors.toList());
    }
}
