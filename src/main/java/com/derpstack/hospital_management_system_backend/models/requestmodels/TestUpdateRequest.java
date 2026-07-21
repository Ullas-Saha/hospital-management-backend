package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.enums.TestType;
import lombok.Getter;

import java.util.List;

@Getter
public class TestUpdateRequest {
    Boolean singlePageReport,
            headingFlag,
            packageFlag,
            formatBasedReport,
            outsource,
            serviceHomeAvailable;

    ServiceType serviceType;
    String gender,
            serviceName,
            diagnosticReportDisplayName,
            globalServiceName,
            details,
            method,
            standardTurnAroundTime,
            rangeSource,
            precaution,
            instructionForPatient,
            reportTemplate;

    Integer testSequence,
            daysForReporting;

    Integer departmentId;

    String explanatoryNote;
}
