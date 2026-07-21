package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.PermissionGroups;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import com.derpstack.hospital_management_system_backend.enums.Modules;
import com.derpstack.hospital_management_system_backend.enums.UserRight;
import com.derpstack.hospital_management_system_backend.enums.UserType;
import lombok.*;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoResponseDTO {
    Integer id;
    String username;
    String email;
    String role;
    List<UserRight> userRights;
    List<Modules> allowedModules;
    List<String> permissions;
    List<String> allowedPages;
    UserType userType;
    @Setter
    String password;

    public static UserInfoResponseDTO fromUser(CompanyUsers user) {
        List<String> actualAllowedPages = user.getAllowedPages();
        user.getPermissionGroups().stream().map(PermissionGroups::getAllowedPages).reduce((a, b) -> {
            a.addAll(b);
            return a;
        }).ifPresent(actualAllowedPages::addAll);

        List<Modules> actualAllowedModules = user.getPermissionGroups().stream()
                .map(PermissionGroups::getModules)
                .reduce((a, b) -> {
                    a.addAll(b);
                    return a;
                }).orElse(user.getUserPass().getModules());

        List<String> actualPermissions = user.getPermissionGroups().stream()
                .map(PermissionGroups::getPermissions)
                .reduce((a, b) -> {
                    a.addAll(b);
                    return a;
                }).orElse(user.getPermissions());

        return UserInfoResponseDTO.builder()
                .id(user.getId())
                .username(user.getUserPass().getUsername())
                .email(user.getUserPass().getEmail())
                .userRights(user.getUserPass().getAuthorities())
                .allowedModules(actualAllowedModules.stream().distinct().toList())
                .permissions(actualPermissions.stream().distinct().toList())
                .allowedPages(actualAllowedPages.stream().distinct().toList())
                .role(user.getRole())
                .userType(user.getUserPass().getUsertype())
                .password(user.getUserPass().getPassword())
                .build();
    }

    public static UserInfoResponseDTO fromUser(UserPass user) {
        return UserInfoResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .userRights(user.getAuthorities())
                .allowedModules(user.getModules())
                .userType(user.getUsertype())
                .role(null)
                .permissions(null)
                .allowedPages(null)
                .build();
    }
}
