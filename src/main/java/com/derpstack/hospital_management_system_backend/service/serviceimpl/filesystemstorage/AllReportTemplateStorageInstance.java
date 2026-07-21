package com.derpstack.hospital_management_system_backend.service.serviceimpl.filesystemstorage;


import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AllReportTemplateStorageInstance {
    ReportTemplateStorageInstance pathology;
    ReportTemplateStorageInstance radiology;
    ReportTemplateStorageInstance doctor;
    ReportTemplateStorageInstance invoice;
}
