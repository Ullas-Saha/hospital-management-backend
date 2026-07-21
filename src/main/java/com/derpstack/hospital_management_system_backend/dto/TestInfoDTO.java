package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestInfoDTO {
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
            serialNumber,
            testChildrenMappingId;
    List<PatientExplanatoryNoteDTO> explanatoryNotes;
    List<PatientInstructionDTO> patientInstructions;
    List<TestsSampleDetailDTO> sampleDetails;
    List<TestMachineDetailDTO> machineDetails;



    public static TestInfoDTO fromTests(Tests test, Integer serialNumber, List<PatientExplanatoryNotes> notes , List<TestPatientInstructions> patientInstructions, List<TestSampleDetails> sampleDetails, List<TestMachineDetails> machineDetails, Integer testChildrenMappingId, Boolean mappingActive) {
        if (test == null) return null;
        Departments department = test.getDepartment();
        while (department.getParent() != null) {
            department = department.getParent();
        }
        return TestInfoDTO.builder()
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
                .serialNumber(serialNumber)
                .serviceType(test.getServiceType())
                .patientInstructions(patientInstructions.stream().map(PatientInstructionDTO::fromTestPatientInstructions).toList())
                .explanatoryNotes(notes.stream().map(PatientExplanatoryNoteDTO::fromPatientExplanatoryNotes).toList())
                .sampleDetails(sampleDetails.stream().map(TestsSampleDetailDTO::fromTestSampleDetails).toList())
                .machineDetails(machineDetails.stream().map(TestMachineDetailDTO::fromTestMachineDetails).toList())
                .mappingActive(mappingActive)
                .testChildrenMappingId(testChildrenMappingId)
                .build();
    }
}
