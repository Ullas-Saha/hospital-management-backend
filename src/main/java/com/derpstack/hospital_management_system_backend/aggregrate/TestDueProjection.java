package com.derpstack.hospital_management_system_backend.aggregrate;

import com.derpstack.hospital_management_system_backend.entities.Departments;

public interface TestDueProjection {
    String getTestName();
    Departments getDepartment();
    Double getDue();
}
