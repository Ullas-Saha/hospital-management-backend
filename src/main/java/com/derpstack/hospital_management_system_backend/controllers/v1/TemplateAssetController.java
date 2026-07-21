package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.ReportTemplateDimensionInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.ReportTemplateStatus;
import com.derpstack.hospital_management_system_backend.dto.ReportTemplateStatusForTypeDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.ReportTemplates;
import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import com.derpstack.hospital_management_system_backend.enums.TemplatePart;
import com.derpstack.hospital_management_system_backend.models.requestmodels.templatesasset.TemplateAssetUploadRequest;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.repositories.ReportTemplatesRepository;
import com.derpstack.hospital_management_system_backend.service.StorageService;
import com.derpstack.hospital_management_system_backend.service.serviceimpl.filesystemstorage.ReportTemplateStorageInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/assets/report")
@Tag(
        name = "Report asset Upload Endpoint",
        description = "Report asset upload related endpoints mainly used to manage template assets like header, footer, and watermark images."
)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TemplateAssetController {
    private final CompanyUserRepository companyUserRepository;
    private final StorageService storageService;
    private final ReportTemplatesRepository reportTemplatesRepository;

    @PostMapping(value = "/upload/{type}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void uploadReportTemplateAssets(
            Authentication authentication,
            @RequestPart(value = "request", required = false) TemplateAssetUploadRequest request,
            @RequestPart(name = "header", required = false) MultipartFile headerFile,
            @RequestPart(name = "watermark", required = false) MultipartFile watermarkFile,
            @RequestPart(name = "footer", required = false) MultipartFile footerFile,
            @PathVariable ReportTemplateType type
    ) {
        Companies company = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        ReportTemplateStorageInfo info = storageService.storeAllReportTemplatesForType(headerFile, watermarkFile, footerFile, company.getId(), type);

        boolean templateExists = reportTemplatesRepository.existsByCompanyAndTemplateType(company, type);

        ReportTemplates reportTemplates;
        if (templateExists) {
            reportTemplates = reportTemplatesRepository.findByCompanyAndTemplateType(company, type).orElseThrow();

            if (info.getHeaderImagePath() != null) reportTemplates.setHeaderPath(info.getHeaderImagePath());
            if (request.getHeaderDimensions() != null) {
                if (request.getHeaderDimensions().getHeight() != null)reportTemplates.setHeaderHeight(request.getHeaderDimensions().getHeight());
                if (request.getHeaderDimensions().getWidth() != null)reportTemplates.setHeaderWidth(request.getHeaderDimensions().getWidth());
            }

            if (info.getWatermarkImagePath() != null) reportTemplates.setWatermarkPath(info.getWatermarkImagePath());
            if (request.getWatermarkDimensions() != null) {
                if (request.getWatermarkDimensions().getHeight() != null) reportTemplates.setWatermarkHeight(request.getWatermarkDimensions().getHeight());
                if (request.getWatermarkDimensions().getWidth() != null) reportTemplates.setWatermarkWidth(request.getWatermarkDimensions().getWidth());
            }

            if (info.getFooterImagePath() != null) reportTemplates.setFooterPath(info.getFooterImagePath());

            if (request.getFooterDimensions() != null) {
                if (request.getFooterDimensions().getHeight() != null) reportTemplates.setFooterHeight(request.getFooterDimensions().getHeight());
                if (request.getFooterDimensions().getWidth() != null) reportTemplates.setFooterWidth(request.getFooterDimensions().getWidth());
            }
        } else {
            reportTemplates = ReportTemplates.builder()
                    .company(company)
                    .headerPath(info.getHeaderImagePath())
                    .headerHeight(request.getHeaderDimensions().getHeight())
                    .headerWidth(request.getHeaderDimensions().getWidth())
                    .watermarkPath(info.getWatermarkImagePath())
                    .watermarkHeight(request.getWatermarkDimensions().getHeight())
                    .watermarkWidth(request.getWatermarkDimensions().getWidth())
                    .footerPath(info.getFooterImagePath())
                    .footerHeight(request.getFooterDimensions().getHeight())
                    .footerWidth(request.getFooterDimensions().getWidth())
                    .templateType(type)
                    .build();
        }
        reportTemplatesRepository.save(reportTemplates);
    }

    @PutMapping(value = "/upload/{type}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public void updateReportTemplateAssets(
            Authentication authentication,
            @RequestPart("request") TemplateAssetUploadRequest request,
            @RequestParam(value = "header", required = false) MultipartFile headerFile,
            @RequestParam(defaultValue = "watermark", required = false) MultipartFile watermarkFile,
            @RequestParam(defaultValue = "footer", required = false) MultipartFile footerFile,
            @PathVariable ReportTemplateType type
    ) {
        Companies company = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        ReportTemplateStorageInfo info = storageService.storeAllReportTemplatesForType(headerFile, watermarkFile, footerFile, company.getId(), type);

        Optional<ReportTemplates> templateOpt = reportTemplatesRepository.findByCompanyAndTemplateType(company, type);
        if (templateOpt.isEmpty()) {
            throw new RuntimeException("Report template not found for the specified type and company.");
        }

        ReportTemplates reportTemplates = templateOpt.get();

        if (headerFile != null) {
            reportTemplates.setHeaderPath(info.getHeaderImagePath());
            reportTemplates.setHeaderHeight(request.getHeaderDimensions().getHeight());
            reportTemplates.setHeaderWidth(request.getHeaderDimensions().getWidth());
        }

        if (watermarkFile != null) {
            reportTemplates.setWatermarkPath(info.getWatermarkImagePath());
            reportTemplates.setWatermarkHeight(request.getWatermarkDimensions().getHeight());
            reportTemplates.setWatermarkWidth(request.getWatermarkDimensions().getWidth());
        }

        if (footerFile != null) {
            reportTemplates.setFooterPath(info.getFooterImagePath());
            reportTemplates.setFooterHeight(request.getFooterDimensions().getHeight());
            reportTemplates.setFooterWidth(request.getFooterDimensions().getWidth());
        }

        reportTemplatesRepository.save(reportTemplates);
    }

    @GetMapping("/get/{type}/{part}")
    public ResponseEntity<?> getReportTemplateAssets(Authentication authentication, @PathVariable ReportTemplateType type, @PathVariable TemplatePart part) throws IOException {
        Companies company = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Optional<ReportTemplates> templateOpt = reportTemplatesRepository.findByCompanyAndTemplateType(company, type);
        if (templateOpt.isEmpty()) return ResponseEntity.notFound().build();

        ReportTemplates template = templateOpt.get();
        Path imagePath;

        switch (part) {
            case header:
                imagePath = storageService.loadTemplate(template.getHeaderPath());
                break;
            case watermark:
                imagePath = storageService.loadTemplate(template.getWatermarkPath());
                break;
            case footer:
                imagePath = storageService.loadTemplate(template.getFooterPath());
                break;
            default:
                return ResponseEntity.badRequest().build();
        }
        byte[] imageBytes = Files.readAllBytes(imagePath);
        return ResponseEntity.ok().contentType(MediaTypeFactory.getMediaType(new UrlResource(imagePath.toUri())).orElse(MediaType.APPLICATION_OCTET_STREAM)).body(imageBytes);
    }

    @GetMapping("/dimensions/{type}")
    ResponseEntity<?> getReportTemplateAssetInfo(Authentication authentication, @PathVariable ReportTemplateType type) {
        Companies company = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();
        Optional<ReportTemplates> templateOpt = reportTemplatesRepository.findByCompanyAndTemplateType(company, type);
        if (templateOpt.isEmpty()) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(ReportTemplateDimensionInfoDTO.from(templateOpt.get()));
    }

    @GetMapping("/status")
    public ResponseEntity<?> getReportTemplateStatus(Authentication authentication) {
        Companies company = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow().getCompany();

        Optional<ReportTemplates> pathologyTemplate = reportTemplatesRepository.findByCompanyAndTemplateType(company, ReportTemplateType.PATHOLOGY);
        Optional<ReportTemplates> radiologyTemplate = reportTemplatesRepository.findByCompanyAndTemplateType(company, ReportTemplateType.RADIOLOGY);
        Optional<ReportTemplates> doctorTemplate = reportTemplatesRepository.findByCompanyAndTemplateType(company, ReportTemplateType.DOCTOR);
        Optional<ReportTemplates> invoiceTemplate = reportTemplatesRepository.findByCompanyAndTemplateType(company, ReportTemplateType.INVOICE);

        ReportTemplateStatusForTypeDTO pathologyStatus;
        if (pathologyTemplate.isPresent()) {
            ReportTemplates pathology = pathologyTemplate.get();
            pathologyStatus = new ReportTemplateStatusForTypeDTO(
                    pathology.getFooterPath() != null,
                    pathology.getHeaderPath() != null,
                    pathology.getWatermarkPath() != null
            );
        } else {
            pathologyStatus = new ReportTemplateStatusForTypeDTO(false, false, false);
        }

        ReportTemplateStatusForTypeDTO radiologyStatus;
        if (radiologyTemplate.isPresent()) {
            ReportTemplates radiology = radiologyTemplate.get();
            radiologyStatus = new ReportTemplateStatusForTypeDTO(
                    radiology.getFooterPath() != null,
                    radiology.getHeaderPath() != null,
                    radiology.getWatermarkPath() != null
            );
        } else {
            radiologyStatus = new ReportTemplateStatusForTypeDTO(false, false, false);
        }

        ReportTemplateStatusForTypeDTO doctorStatus;
        if (doctorTemplate.isPresent()) {
            ReportTemplates doctor = doctorTemplate.get();
            doctorStatus = new ReportTemplateStatusForTypeDTO(
                    doctor.getFooterPath() != null,
                    doctor.getHeaderPath() != null,
                    doctor.getWatermarkPath() != null
            );
        } else {
            doctorStatus = new ReportTemplateStatusForTypeDTO(false, false, false);
        }

        ReportTemplateStatusForTypeDTO invoiceStatus;
        if (invoiceTemplate.isPresent()) {
            ReportTemplates invoice = invoiceTemplate.get();
            invoiceStatus = new ReportTemplateStatusForTypeDTO(
                    invoice.getFooterPath() != null,
                    invoice.getHeaderPath() != null,
                    invoice.getWatermarkPath() != null
            );
        } else {
            invoiceStatus = new ReportTemplateStatusForTypeDTO(false, false, false);
        }

        return  ResponseEntity.ok(
                new ReportTemplateStatus(
                        pathologyStatus,
                        radiologyStatus,
                        doctorStatus,
                        invoiceStatus
                )
        );
    }
}
