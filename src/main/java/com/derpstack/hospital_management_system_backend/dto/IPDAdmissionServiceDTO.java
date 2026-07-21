package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.IPDAdmissionServiceMapping;

import java.util.List;

public record IPDAdmissionServiceDTO(
        Integer admissionId,
        List<IPDServiceMappingIdDTO<TestMinimalInfoDTO>> diagnosticService,
        List<IPDServiceMappingIdDTO<IPDServiceDTO>> ipdServices
) {
    public static IPDAdmissionServiceDTO from(List<IPDAdmissionServiceMapping> mappings) {
        if (mappings.isEmpty()) {
            return new IPDAdmissionServiceDTO(null, List.of(), List.of());
        }
        Integer admissionId = mappings.getFirst().getAdmission().getId();
        List<IPDServiceMappingIdDTO<TestMinimalInfoDTO>> diagnosticTests = mappings.stream()
                .filter(mapping -> mapping.getDiagnosticService() != null)
                .map(mapping ->
                    IPDServiceMappingIdDTO.from(mapping, TestMinimalInfoDTO.from(mapping.getDiagnosticService(), mapping.getBookedBy()), null)
                ).toList();
        List<IPDServiceMappingIdDTO<IPDServiceDTO>> ipdServices = mappings.stream()
                .filter(mapping -> mapping.getIpdService() != null)
                .map(mapping -> IPDServiceMappingIdDTO.from(mapping, IPDServiceDTO.from(mapping.getIpdService(), null, mapping.getBookedBy()), null))
                .toList();
        return new IPDAdmissionServiceDTO(admissionId, diagnosticTests, ipdServices);
    }
}
