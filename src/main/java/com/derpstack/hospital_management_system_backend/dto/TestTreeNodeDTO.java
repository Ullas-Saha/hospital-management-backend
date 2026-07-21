package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;
import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TestTreeNodeDTO {
    Integer testChildMappingId;
    Integer testId;
    String name;
    Boolean mappingActive;
    List<TestTreeNodeDTO> children;
    List<TestTreeNodeDTO> parameters;
}
