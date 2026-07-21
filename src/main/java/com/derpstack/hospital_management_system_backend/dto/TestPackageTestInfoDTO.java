package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestPackageTestInfoDTO {
    Integer id,
            subDepartmentId;
    Boolean singlePageReport,
            headingFlag,
            packageFlag,
            formatBasedReport,
            outsource,
            serviceHomeAvailable,
            serviceActive,
            testActiveInPackage;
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



    public static TestPackageTestInfoDTO fromTestPackageTest(TestPackageTests packageTest) {
        Tests test = packageTest.getTest();
        return TestPackageTestInfoDTO.builder()
                .id(test.getId())
                .serviceActive(test.getActive())
                .testActiveInPackage(packageTest.getActive())
                .singlePageReport(test.getSinglePageReport())
                .headingFlag(test.getHeadingFlag())
                .packageFlag(test.getPackageFlag())
                .formatBasedReport(test.getFormatBasedReport())
                .outsource(test.getOutsource())
                .serviceHomeAvailable(test.getServiceHomeAvailable())
                .gender(test.getGender())
                .serviceName(test.getServiceName())
                .diagnosticReportDisplayName(test.getDiagnosticReportDisplayName())
                .globalServiceName(test.getGlobalServiceName())
                .subDepartmentName(test.getDepartmentType())
                .details(test.getDetails())
                .method(test.getMethod())
                .standardTurnAroundTime(test.getStandardTurnAroundTime())
                .rangeSource(test.getRangeSource())
                .precaution(test.getPrecaution())
                .testSequence(test.getTestSequence())
                .daysForReporting(test.getDaysForReporting())
                .subDepartmentId(test.getDepartment().getId())
                .instructionForPatient(test.getInstructionForPatient())
                .reportTemplate(test.getReportTemplate())
                .serviceType(test.getServiceType())
                .build();
    }
}
