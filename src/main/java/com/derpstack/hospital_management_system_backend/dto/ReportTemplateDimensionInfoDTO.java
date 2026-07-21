package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.ReportTemplates;
import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public record ReportTemplateDimensionInfoDTO(
        String footerPath,
        Double footerHeight,
        Double footerWidth,
        String headerPath,
        Double headerHeight,
        Double headerWidth,
        String watermarkPath,
        Double watermarkHeight,
        Double watermarkWidth,
        ReportTemplateType templateType
) {
    public static ReportTemplateDimensionInfoDTO from(ReportTemplates template) {
        return new ReportTemplateDimensionInfoDTO(
                template.getFooterPath(),
                template.getFooterHeight(),
                template.getFooterWidth(),
                template.getHeaderPath(),
                template.getHeaderHeight(),
                template.getHeaderWidth(),
                template.getWatermarkPath(),
                template.getWatermarkHeight(),
                template.getWatermarkWidth(),
                template.getTemplateType()
        );
    }
}
