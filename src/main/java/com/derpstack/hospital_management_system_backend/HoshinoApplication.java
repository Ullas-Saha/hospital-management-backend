package com.derpstack.hospital_management_system_backend;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableTransactionManagement
@EnableConfigurationProperties
public class HoshinoApplication {

    public static void main(String[] args) {
        SpringApplication.run(HoshinoApplication.class, args);
    }

}
