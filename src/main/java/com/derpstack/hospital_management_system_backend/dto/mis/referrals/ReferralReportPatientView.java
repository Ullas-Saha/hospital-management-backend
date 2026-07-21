package com.derpstack.hospital_management_system_backend.dto.mis.referrals;

import com.derpstack.hospital_management_system_backend.dto.PatientInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;

public record ReferralReportPatientView(
        PatientInfoDTO patient,
        Double billTotal,
        Double discount,
        Double netBill,
        Double grossReff,
        Double netReff
) {
    public static ReferralReportPatientView from(TestBookings booking, Double grossReff, Double netReff) {
        Double calculatedDiscount = booking.getDiscPercentage() != null && booking.getBillTotal() != 0
                ? (booking.getBillTotal() * booking.getDiscPercentage()) / 100
                : booking.getDiscount() != null ? booking.getDiscount() : 0;
        return new ReferralReportPatientView(
                PatientInfoDTO.fromPatient(booking.getPatient()),
                booking.getBillTotal(),
                calculatedDiscount,
                booking.getNetTotal(),
                grossReff,
                netReff
        );
    }
}
