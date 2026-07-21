package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import com.derpstack.hospital_management_system_backend.service.serviceimpl.filesystemstorage.ReportTemplateStorageInfo;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.stream.Stream;

public interface StorageService {

    void init();

    String storeDoctorSignature(Integer companyId,Integer doctorId, MultipartFile file);


    Stream<Path> loadAll();

    Path load(Integer companyId, String filename);

    Path loadTemplate(String templateFilePath);

    Path loadSignature(Integer companyId, Integer doctorId, String extension);

    Resource loadAsResource(Integer companyId, String filepath);
    Resource loadSignatureAsResource(Integer companyId, Integer doctorId, String extension);

    void deleteAll();

    ReportTemplateStorageInfo storeAllReportTemplatesForType(MultipartFile headerImage, MultipartFile watermarkImage, MultipartFile footerImage, Integer companyId, ReportTemplateType templateType);

}
