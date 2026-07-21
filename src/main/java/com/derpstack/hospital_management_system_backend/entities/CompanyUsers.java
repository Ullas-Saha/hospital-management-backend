package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.models.requestmodels.CompanyUserUpdateRequestForSuperAdmin;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "company_users")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyUsers {
    @Id
    Integer id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    UserPass userPass;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    Companies company;

    @Setter
    String code;

    @NotNull
    String name;

    String role;

    String gender;

    @NotNull
    String address;
    @NotNull
    String phone;

    @CreationTimestamp
    Timestamp createdAt;

    @UpdateTimestamp
    Timestamp updatedAt;

    Boolean active;

    @Setter
    List<String> permissions;

    @Setter
    List<String> allowedPages;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "company_users_permission_groups",
            joinColumns = @JoinColumn(name = "company_user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_group_id")
    )
    List<PermissionGroups> permissionGroups;

    public static CompanyUsers updateFromCompanyUserUpdateRequestForSuperAdmin(CompanyUsers companyUser, CompanyUserUpdateRequestForSuperAdmin request, Companies company, UserPass userPass) {
        companyUser.setUserPass(userPass);
        companyUser.setCompany(company);
        companyUser.setCode(request.getCompanyCode());
        companyUser.setName(request.getName());
        companyUser.setGender(request.getGender());
        companyUser.setAddress(request.getAddress());
        companyUser.setPhone(request.getPhone());
        companyUser.setActive(request.getActive());
        companyUser.setPermissions(request.getPermissions());
        companyUser.setAllowedPages(request.getAllowedPages());
        return companyUser;
    }
}
