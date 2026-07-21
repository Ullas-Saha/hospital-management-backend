package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.enums.TestType;
import lombok.Getter;

import java.util.List;

@Getter
public class TestCreationRequestWithDeptID {
    Integer departmentId;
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
    List<MachineDetailCreationRequest> testMachines;
    List<SampleDetailCreationRequest> testSamples;

    List<PatientInstructionCreationRequest> patientInstruction;
    TestType testType;
}
