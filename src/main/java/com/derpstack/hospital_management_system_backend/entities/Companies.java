package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.converters.StringListConverter;
import com.derpstack.hospital_management_system_backend.converters.UserModuleListConverter;
import com.derpstack.hospital_management_system_backend.enums.CompanyType;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "companies")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Companies {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Column(unique = true)
    @Setter
    String code;

    @NotNull
    String name;

    @NotNull
    String gst;

    @NotNull
    String licenseNo;

    @NotNull
    CompanyType companyType;

    @NotNull
    String address;

    @NotNull
    String phone;

    @NotNull
    String email;

    @Convert(converter = UserModuleListConverter.class)
    List<Modules> modulesAllowed;

    @NotNull
    String website;

    @CreationTimestamp
    Timestamp createdAt;

    @Column(columnDefinition = "boolean default true")
    @Setter
    Boolean active;

    @NotNull
    Timestamp validFrom;

    @NotNull
    Timestamp validTo;

    @NotNull
    Double projectAmount;

    @NotNull
    Double subscriptionAmount;

    @Setter
    @OneToOne(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    TermsAndConditions termsAndConditions;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Companies company = (Companies) obj;
        return id == company.id;
    }
}
