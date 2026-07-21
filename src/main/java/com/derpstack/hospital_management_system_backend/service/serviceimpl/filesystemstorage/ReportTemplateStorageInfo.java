package com.derpstack.hospital_management_system_backend.service.serviceimpl.filesystemstorage;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportTemplateStorageInfo {
    String headerImagePath;
    String watermarkImagePath;
    String footerImagePath;
}