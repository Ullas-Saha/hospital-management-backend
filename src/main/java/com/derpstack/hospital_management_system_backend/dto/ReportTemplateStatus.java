package com.derpstack.hospital_management_system_backend.dto;

public record ReportTemplateStatus(
        ReportTemplateStatusForTypeDTO pathology,
        ReportTemplateStatusForTypeDTO radiology,
        ReportTemplateStatusForTypeDTO doctor,
        ReportTemplateStatusForTypeDTO invoice
) {
}
