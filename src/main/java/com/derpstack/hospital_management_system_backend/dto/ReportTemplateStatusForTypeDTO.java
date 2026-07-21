package com.derpstack.hospital_management_system_backend.dto;

public record ReportTemplateStatusForTypeDTO(
        Boolean footerSet,
        Boolean headerSet,
        Boolean watermarkSet
) {

}
