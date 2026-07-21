package com.derpstack.hospital_management_system_backend.config;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Configuration
@ConfigurationProperties("storage.file-storage.location")
public class StorageConfig {
    String prefix;
    String signatures;
    String reportTemplateImages;
}
