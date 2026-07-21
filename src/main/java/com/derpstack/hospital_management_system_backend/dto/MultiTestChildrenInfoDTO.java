package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MultiTestChildrenInfoDTO {
    Integer lastSerialNumber;
    Integer parentId;
    String parentName;
    List<TestInfoDTO> children;
    List<ParameterInfoDTO> parameters;
}
