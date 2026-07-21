package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import lombok.Getter;


@Getter
public class TestEditRequest{
    Integer testId;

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
            subDepartmentName,
            details,
            method,
            standardTurnAroundTime,
            rangeSource,
            precaution,
            instructionForPatient,
            reportTemplate;

    Integer testSequence,
            daysForReporting;

    String explanatoryNote;
}
