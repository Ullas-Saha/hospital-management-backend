package com.derpstack.hospital_management_system_backend.dto;

import lombok.*;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ParameterTreeNodeDTO {
    Integer parameterId;
    String name;
    List<ParameterTreeNodeDTO> children;
}
