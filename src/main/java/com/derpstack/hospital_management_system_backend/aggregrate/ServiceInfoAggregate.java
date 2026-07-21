package com.derpstack.hospital_management_system_backend.aggregrate;

public interface ServiceInfoAggregate {
    int getTotalTests();
    int getTotalActiveTests();
    int getTotalInactiveTests();
    int getTotalTestsWithCharges();
    int getTotalTestsWithoutCharges();
}
