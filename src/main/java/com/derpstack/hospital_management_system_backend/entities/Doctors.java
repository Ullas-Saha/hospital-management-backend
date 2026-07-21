package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.IpType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Doctors extends GeneralUser{

    @Id
    Integer id;

    @ManyToOne
    @JoinColumn(name = "id", referencedColumnName = "id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @MapsId
    CompanyUsers companyUser;

    String speciality;
    String altName;
    String altName2;
    String regNo;
    String religion;
    String gender;
    String identifier;
    String address;
    String pinCode;
    String dob;
    String appointDate;
    String whatsappNo;
    String degree;
    Boolean married;
    String anniversary;
    Boolean spouseDoctor;
    String spouseName;
    Integer noOfChildren;
    Boolean drinks;
    String typeOfDrink;
    Boolean movies;
    String movieLang;
    Boolean cricket;
    Boolean football;
    Boolean music;
    String phone;
    String musicLang;
    String mktExecName;
    String type;
    String signaturePath;
    String position;
    Boolean active;
}