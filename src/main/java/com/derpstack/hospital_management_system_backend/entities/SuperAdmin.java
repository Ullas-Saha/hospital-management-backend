package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "super_admin")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdmin {
    @Id
    Integer id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private UserPass userPass;

    @NotNull
    String fullName;
    @CreationTimestamp
    Timestamp registeredAt;
    Integer otp;
}
