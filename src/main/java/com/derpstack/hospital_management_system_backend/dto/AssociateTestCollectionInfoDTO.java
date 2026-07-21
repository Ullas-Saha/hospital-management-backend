package com.derpstack.hospital_management_system_backend.dto;

import java.util.List;

public record AssociateTestCollectionInfoDTO(
        List<AssociateTestInfoDTO> tests,
        List<IPDServiceDTO> ipdServices
) {
}
