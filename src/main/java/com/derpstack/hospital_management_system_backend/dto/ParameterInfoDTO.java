package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.TestChildren;
import com.derpstack.hospital_management_system_backend.entities.TestParameterChildren;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ParameterInfoDTO {
    Integer serialNumber;
    Integer id;
    Integer subDepartmentId;
    String subDepartmentName;
    String parameterName;
    String reportDisplayName;
    String serviceType;
    String method;
    String details;
    Boolean active;
    Boolean mappingActive;
    Integer testChildrenMappingId;

    public static ParameterInfoDTO fromParameter(Parameters parameters) {
        return ParameterInfoDTO.builder()
                .id(parameters.getId())
                .subDepartmentId(parameters.getSubDepartment().getId())
                .subDepartmentName(parameters.getSubDepartment().getName())
                .parameterName(parameters.getParameterName())
                .reportDisplayName(parameters.getReportDisplayName())
                .serviceType(parameters.getServiceType())
                .method(parameters.getMethod())
                .details(parameters.getDetails())
                .active(parameters.getActive())
                .build();
    }

    public static ParameterInfoDTO fromTestParameterChildren(TestChildren testParameterChildren) {
        return ParameterInfoDTO.builder()
                .testChildrenMappingId(testParameterChildren.getId())
                .mappingActive(testParameterChildren.getActive())
                .serialNumber(testParameterChildren.getSerialNumber())
                .id(testParameterChildren.getParameters().getChild().getId())
                .subDepartmentId(testParameterChildren.getParameters().getChild().getSubDepartment().getId())
                .subDepartmentName(testParameterChildren.getParameters().getChild().getSubDepartment().getName())
                .parameterName(testParameterChildren.getParameters().getChild().getParameterName())
                .reportDisplayName(testParameterChildren.getParameters().getChild().getReportDisplayName())
                .serviceType(testParameterChildren.getParameters().getChild().getServiceType())
                .method(testParameterChildren.getParameters().getChild().getMethod())
                .details(testParameterChildren.getParameters().getChild().getDetails())
                .active(testParameterChildren.getParameters().getActive())
                .build();
    }
}
