package com.derpstack.hospital_management_system_backend.eventslisteners;

import com.derpstack.hospital_management_system_backend.config.AdminCredentialConfig;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.*;
import com.derpstack.hospital_management_system_backend.repositories.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OnApplicationStartup {
    SuperAdminRepository superAdminRepository;
    AdminCredentialConfig adminCredentialConfig;
    PasswordEncoder passwordEncoder;
    CompanyRepository companyRepository;
    UserPassRepository userPassRepository;
    AssociatesRepository associatesRepository;
    CompanyUserRepository companyUserRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void runStartUpTasks() {
        Optional<UserPass> userPassOptional = userPassRepository.findByUsername(adminCredentialConfig.getUsername());
        if (userPassOptional.isPresent()) {
            log.info("Super Admin already exists. Skipping creation.");
            return;
        }
        UserPass userPass = UserPass.builder()
                .modules(new ArrayList<>())
                .username(adminCredentialConfig.getUsername())
                .password(passwordEncoder.encode(adminCredentialConfig.getPassword()))
                .email(adminCredentialConfig.getEmail())
                .rights(List.of(UserRight.SUPER_ADMIN))
                .usertype(UserType.SUPER_ADMIN)
                .build();

        SuperAdmin superAdmin = SuperAdmin
                .builder()
                .userPass(userPass)
                .fullName(adminCredentialConfig.getName())
                .build();
        superAdminRepository.save(superAdmin);

        Companies exampleCompany = Companies.builder()
                .code("CMP001")
                .name("Tech Innovators Ltd.")
                .gst("27ABCDE1234F1Z5")
                .licenseNo("LIC20231234")
                .companyType(CompanyType.INDIVIDUAL)
                .address("123 Silicon Valley, CA")
                .phone("+1-800-555-0199")
                .email("contact@techinnovators.com")
                .modulesAllowed(Arrays.asList(Modules.ADMIN, Modules.MASTER, Modules.RECEPTION, Modules.PATHOLOGY, Modules.RADIOLOGY, Modules.DOCTOR_CONSULTATION, Modules.MIS, Modules.IPD, Modules.REFERRAL))
                .website("https://www.techinnovators.com")
                .validFrom(Timestamp.valueOf("2024-01-01 00:00:00"))
                .validTo(Timestamp.valueOf("2025-01-01 00:00:00"))
                .projectAmount(50000.0)
                .subscriptionAmount(1200.0)
                .active(true)
                .build();

        companyRepository.save(exampleCompany);

        UserPass companyUserPass = UserPass.builder()
                .modules(exampleCompany.getModulesAllowed())
                .username("ramlal")
                .password(passwordEncoder.encode("1234"))
                .email("ramlal@gmail.com")
                .rights(List.of(UserRight.COMPANY_ADMIN, UserRight.MASTER))
                .build();

        CompanyUsers companyUser = CompanyUsers.builder()
                .company(exampleCompany)
                .userPass(companyUserPass)
                .code("CMPUSR001")
                .name("Ram Lal")
                .gender("Male")
                .address("XYZ Street, Kolkata, West Bengal")
                .phone("+91-9876543210")
                .active(true)
                .build();

        companyUserRepository.save(companyUser);

        Associates associate = Associates.builder()
                .company(exampleCompany)
                .associateProviderType(AssociateType.ASSOCIATE)
                .name("OPD")
                .alternativeName("Outpatient Department")
                .address("123 Elm Street, Springfield, IL, 62704")
                .country("USA")
                .state("Illinois")
                .district("Sangamon")
                .cityOrVillage("Springfield")
                .pincode("62704")
                .mobileNo1("+1-555-123-4567")
                .mobileNo2("+1-555-765-4321")
                .emailId("opd@hospital.com")
                .contactPerson1Name("John Doe")
                .contactPerson1Phone("+1-555-987-6543")
                .contactPerson1Position("Manager")
                .contactPerson1Sex("Male")
                .contactPerson1Religion("Christianity")
                .contactPerson2Name("Jane Doe")
                .contactPerson2Phone("+1-555-654-3210")
                .contactPerson2Position("Assistant Manager")
                .contactPerson2Sex("Female")
                .contactPerson2Religion("Christianity")
                .appointDate(new Timestamp(System.currentTimeMillis()))
                .defaultReportDeliveryPlace("Main Office")
                .nameInBill(true)
                .saleCredit(true)
                .specialRateProvided(false)
                .active(true)
                .creditLimit(10000.0)
                .creditLimitDuration("30 days")
                .build();

        associatesRepository.save(associate);

        System.out.printf("New Super Admin created - Username: %s     Password: %s", adminCredentialConfig.getUsername(), adminCredentialConfig.getPassword());

    }
}
