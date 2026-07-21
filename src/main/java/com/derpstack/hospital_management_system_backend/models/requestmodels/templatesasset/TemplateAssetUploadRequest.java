package com.derpstack.hospital_management_system_backend.models.requestmodels.templatesasset;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TemplateAssetUploadRequest {
    TemplateAssetDimensionDefinition headerDimensions;
    TemplateAssetDimensionDefinition footerDimensions;
    TemplateAssetDimensionDefinition watermarkDimensions;
}
