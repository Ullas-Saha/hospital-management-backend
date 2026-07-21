package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.IpType;
import com.derpstack.hospital_management_system_backend.enums.ReferralCalculationType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import com.derpstack.hospital_management_system_backend.enums.ReferralModeType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "referrals")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Referrals {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "company", nullable = false)
    Companies company;

    Boolean referral;

//    String referralType;
//
//    Double refValue;

    @Enumerated(EnumType.STRING)
    ReferralModeType refMode;

    @Column
    String nameInCheque; //asso

    @Column
    String panNo;

    String tdsField;

    @Column
    Boolean tds;

    @ManyToOne
    MarketExec marketExec;

    @ManyToOne
    Doctors doctor;

    @ManyToOne
    Associates associate;

    @Enumerated(EnumType.STRING)
    IpType ipType;

    ReferralCalculationType calculationType;

    // Many-to-Many relationship with GlobalReferrals
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "referrals_global_referrals",
            joinColumns = @JoinColumn(name = "referral_id"),
            inverseJoinColumns = @JoinColumn(name = "global_referral_id")
    )
    Set<GlobalReferrals> globalReferrals;

    // Many-to-Many relationship with SelfReferrals
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "referrals_self_referrals",
            joinColumns = @JoinColumn(name = "referral_id"),
            inverseJoinColumns = @JoinColumn(name = "self_referral_id")
    )
    Set<SelfReferrals> selfReferrals;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;
}