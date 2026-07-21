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
public class TestMinimalInfoDTO {
    Integer id,
            subDepartmentId, departmentId;
    Boolean singlePageReport,
            headingFlag,
            packageFlag,
            formatBasedReport,
            outsource,
            serviceHomeAvailable,
            active,
            mappingActive;
    ServiceType serviceType;
    String gender,
            serviceName,
            diagnosticReportDisplayName,
            globalServiceName,
            subDepartmentName,
            departmentName,
            details,
            method,
            standardTurnAroundTime,
            rangeSource,
            precaution,
            instructionForPatient,
            reportTemplate;
    Integer testSequence,
            daysForReporting,
            testChildrenMappingId;

    CompanyUserMinimalInfoDTO bookedBy;

    public static TestMinimalInfoDTO from(Tests test, CompanyUsers bookedBy) {
        if (test == null) return null;
        Departments department = test.getDepartment();
        while (department.getParent() != null) {
            department = department.getParent();
        }
        return TestMinimalInfoDTO.builder()
                .id(test.getId())
                .active(test.getActive())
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
                .departmentName(department.getName())
                .details(test.getDetails())
                .method(test.getMethod())
                .standardTurnAroundTime(test.getStandardTurnAroundTime())
                .rangeSource(test.getRangeSource())
                .precaution(test.getPrecaution())
                .testSequence(test.getTestSequence())
                .daysForReporting(test.getDaysForReporting())
                .subDepartmentId(test.getDepartment().getId())
                .departmentId(department.getId())
                .instructionForPatient(test.getInstructionForPatient())
                .reportTemplate(test.getReportTemplate())
                .serviceType(test.getServiceType())
                .bookedBy(CompanyUserMinimalInfoDTO.fromCompanyUsers(bookedBy))
                .build();
    }
}
