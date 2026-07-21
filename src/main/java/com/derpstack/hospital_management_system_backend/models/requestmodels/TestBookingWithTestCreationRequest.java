package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.util.List;

@Getter
public class TestBookingWithTestCreationRequest {
    TestBookingCreationRequest testBooking;
    List<TestBookingTestCreationRequest> tests;
    List<TestBookingTestPackageCreationRequest> testPackages;
}
