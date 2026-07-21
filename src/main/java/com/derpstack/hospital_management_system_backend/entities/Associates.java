package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.AssociateType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import java.sql.Timestamp;

@Entity
@Table(name = "associates")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Associates extends GeneralUser{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JoinColumn(name = "company", nullable = false)
    Companies company;

    @Enumerated(EnumType.STRING)
    @Column(name = "associate_provider_type", nullable = false)
    AssociateType associateProviderType;

    @Column(name = "name", nullable = false)
    String name;

    @Column(name = "alternative_name")
    String alternativeName;

    @Column(name = "address")
    String address;

    @Column(name = "country")
    String country;

    @Column(name = "state")
    String state;

    @Column(name = "district")
    String district;

    @Column(name = "city_or_village")
    String cityOrVillage;

    @Column(name = "pincode")
    String pincode;

    @Column(name = "mobile_no_1")
    String mobileNo1;

    @Column(name = "mobile_no_2")
    String mobileNo2;

    @Column(name = "email_id")
    String emailId;

    @Column(name = "contact_person_1_name")
    String contactPerson1Name;

    @Column(name = "contact_person_1_phone")
    String contactPerson1Phone;

    @Column(name = "contact_person_1_position")
    String contactPerson1Position;

    @Column(name = "contact_person_1_sex")
    String contactPerson1Sex;

    @Column(name = "contact_person_1_religion")
    String contactPerson1Religion;

    @Column(name = "contact_person_2_name")
    String contactPerson2Name;

    @Column(name = "contact_person_2_phone")
    String contactPerson2Phone;

    @Column(name = "contact_person_2_position")
    String contactPerson2Position;

    @Column(name = "contact_person_2_sex")
    String contactPerson2Sex;

    @Column(name = "contact_person_2_religion")
    String contactPerson2Religion;

    @Column(name = "appoint_date")
    Timestamp appointDate;

    @Column(name = "default_report_delivery_place")
    String defaultReportDeliveryPlace;

    @Column(name = "name_in_bill")
    Boolean nameInBill;

    @Column(name = "sale_credit")
    Boolean saleCredit;

    @Column(name = "special_rate_provided")
    Boolean specialRateProvided;

    @Column(name = "active")
    Boolean active;

    @Column(name = "credit_limit")
    Double creditLimit;

    @Column(name = "credit_limit_duration")
    String creditLimitDuration;
}