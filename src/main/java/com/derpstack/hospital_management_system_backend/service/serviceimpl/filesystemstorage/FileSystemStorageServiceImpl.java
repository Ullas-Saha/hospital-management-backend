package com.derpstack.hospital_management_system_backend.service.serviceimpl.filesystemstorage;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import com.derpstack.hospital_management_system_backend.config.StorageConfig;
import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import com.derpstack.hospital_management_system_backend.exceptions.StorageException;
import com.derpstack.hospital_management_system_backend.exceptions.StorageFileNotFoundException;
import com.derpstack.hospital_management_system_backend.service.StorageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FileSystemStorageServiceImpl implements StorageService {
    Path rootLocation;
    Path signatureLocation;
    Path reportTemplateLocation;

    @Autowired
    public FileSystemStorageServiceImpl(StorageConfig storageConfig) {

        if (storageConfig.getPrefix().trim().isEmpty()) {
            throw new StorageException("File upload location can not be Empty.");
        }

        this.rootLocation = Paths.get(storageConfig.getPrefix());
        this.signatureLocation = Paths.get(storageConfig.getPrefix() + storageConfig.getSignatures());
        this.reportTemplateLocation = Paths.get(storageConfig.getPrefix() + storageConfig.getReportTemplateImages());
    }

    @Override
    public String storeDoctorSignature(Integer companyId, Integer doctorId, MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }
            String path = "%s/%s.%s".formatted(String.valueOf(companyId), String.valueOf(doctorId), Objects.requireNonNull(file.getOriginalFilename()).split("\\.")[1]);
            Path destinationFile = signatureLocation.resolve(
                            Paths.get(path))
                    .normalize().toAbsolutePath();
            Files.createDirectories(destinationFile.getParent());
            log.info("Storing file at {}", destinationFile);
//            if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())) {
//                // This is a security check
//                throw new StorageException(
//                        "Cannot store file outside current directory.");
//            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            return path;
        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.rootLocation, 1)
                    .filter(path -> !path.equals(this.rootLocation))
                    .map(this.rootLocation::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }

    }

    @Override
    public Path load(Integer companyId, String filename) {
        return rootLocation.resolve(companyId + "/" + filename);
    }

    @Override
    public Path loadSignature(Integer companyId, Integer doctorId, String extension) {
        return rootLocation.resolve(companyId + "/" + doctorId + "." + extension);
    }

    @Override
    public Resource loadAsResource(Integer companyId, String filePath) {
        try {
            Path file = load(companyId, filePath);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new StorageFileNotFoundException(
                        "Could not read file: " + companyId + "/" + filePath);

            }
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filePath, e);
        }
    }

    @Override
    public Resource loadSignatureAsResource(Integer companyId, Integer doctorId, String extension) {
        try {
            Path file = loadSignature(companyId, doctorId, extension);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new StorageFileNotFoundException(
                        "Could not read file: " + companyId + "/" + doctorId + "." + extension);

            }
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + companyId + "/" + doctorId + "." + extension, e);
        }
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(rootLocation.toFile());
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    public String storeReportTemplate(MultipartFile file, ReportTemplateType reportTemplateType, Integer companyId) {
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }
            UUID uuid = UUID.randomUUID();
            String templateFolder = getReportTemplateTypeString(reportTemplateType);
            String path = "%s/%d/%s.%s".formatted(templateFolder, companyId, uuid.toString(), Objects.requireNonNull(Objects.requireNonNull(file.getOriginalFilename()).split("\\.")[1]));
            Path destinationFile = reportTemplateLocation.resolve(
                            Paths.get(path))
                    .normalize().toAbsolutePath();
            Files.createDirectories(destinationFile.getParent());
            log.info("Storing file at {}", destinationFile);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            return path;
        } catch (IOException e) {
            throw new StorageException("Failed to store file.", e);
        }
    }

    @Override
    public Path loadTemplate(String templateFilePath) {
        return reportTemplateLocation.resolve(templateFilePath);
    }

    @Override
    public ReportTemplateStorageInfo storeAllReportTemplatesForType(MultipartFile headerImage, MultipartFile watermarkImage, MultipartFile footerImage, Integer companyId, ReportTemplateType templateType) {
        String headerImagePath = headerImage == null ? null : storeReportTemplate(headerImage, templateType, companyId);
        String watermarkImagePath = watermarkImage == null ? null : storeReportTemplate(watermarkImage, templateType, companyId);
        String footerImagePath = footerImage == null ? null : storeReportTemplate(footerImage, templateType, companyId);
        return new ReportTemplateStorageInfo(headerImagePath, watermarkImagePath, footerImagePath);
    }

    private String getReportTemplateTypeString(ReportTemplateType templateType) {
        return switch (templateType) {
            case PATHOLOGY -> "pathology";
            case RADIOLOGY -> "radiology";
            case DOCTOR -> "doctor";
            case INVOICE -> "invoice";
            case null -> throw new StorageException("Invalid report template type");
        };
    }
}
