package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.enums.IpType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DoctorInfoDTO {
    Integer id;
    String name;
    String email;
    String username;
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
    String musicLang;
    String type;
    String phone;
    String position;
    String speciality;
    List<ReferralInfoDTO> referral;
    Boolean active;

    public static DoctorInfoDTO fromEntity(Doctors doctor, List<Referrals> referrals) {
        if (doctor == null) return null;
        return DoctorInfoDTO.builder()
                .id(doctor.getId())
                .name(doctor.getCompanyUser().getName())
                .altName(doctor.getAltName())
                .altName2(doctor.getAltName2())
                .regNo(doctor.getRegNo())
                .religion(doctor.getReligion())
                .gender(doctor.getGender())
                .identifier(doctor.getIdentifier())
                .address(doctor.getAddress())
                .pinCode(doctor.getPinCode())
                .dob(doctor.getDob())
                .appointDate(doctor.getAppointDate())
                .whatsappNo(doctor.getWhatsappNo())
                .degree(doctor.getDegree())
                .married(doctor.getMarried())
                .anniversary(doctor.getAnniversary())
                .spouseDoctor(doctor.getSpouseDoctor())
                .phone(doctor.getPhone())
                .spouseName(doctor.getSpouseName())
                .noOfChildren(doctor.getNoOfChildren())
                .drinks(doctor.getDrinks())
                .typeOfDrink(doctor.getTypeOfDrink())
                .movies(doctor.getMovies())
                .movieLang(doctor.getMovieLang())
                .cricket(doctor.getCricket())
                .football(doctor.getFootball())
                .music(doctor.getMusic())
                .musicLang(doctor.getMusicLang())
                .type(doctor.getType())
                .position(doctor.getPosition())
                .speciality(doctor.getSpeciality())
                .email(doctor.getCompanyUser().getUserPass().getEmail())
                .username(doctor.getCompanyUser().getUserPass().getUsername())
                .active(doctor.getActive())
                .referral(referrals.stream().map(ReferralInfoDTO::fromReferrals).toList())
                .build();
    }
}