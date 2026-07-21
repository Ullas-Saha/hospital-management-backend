package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.converters.UserRightListConverter;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserUpdateRequestForSuperAdmin;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.List;

@Entity
@Table(name = "user_pass")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Component
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserPass implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;
    @Column(unique = true, nullable = false)
    @NotNull
    String username;
    String email;
    @Column(nullable = false)
    String password;

    List<UserRight> rights;

    List<Modules> modules;

    @Enumerated(EnumType.STRING)
    UserType usertype;
    
    @Override
    public List<UserRight> getAuthorities() {
        return rights;
    }

    public static UserPass fromCompanyUsersRegistrationRequest(CompanyUserCreationRequest request) {
        return UserPass.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }

    public static UserPass updateFromCompanyUserUpdateRequestForSuperAdmin(UserPass userPass,CompanyUserUpdateRequestForSuperAdmin request) {
        userPass.setUsername(request.getUsername());
        userPass.setEmail(request.getEmail());
        userPass.setPassword(request.getPassword());
        userPass.setRights(request.getRights());
        userPass.setModules(request.getModules());
        userPass.setUsertype(request.getUserType());
        return userPass;
    }
}