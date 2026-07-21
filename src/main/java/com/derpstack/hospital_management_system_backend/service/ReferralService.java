package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.GrossAndNetReffCalcOutput;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.enums.RegularUserType;

public interface ReferralService {
    GrossAndNetReffCalcOutput calculateGrossNetReferralAmount(TestBookings bookings, RegularUserType userType);
}
