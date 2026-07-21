package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.Modules;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Entity
@Table(name = "permissions_groups")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
public class PermissionGroups {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Companies company;

    List<String> allowedPages;
    List<String> permissions;

    List<Modules> modules;

    @ManyToMany(mappedBy = "permissionGroups")
    List<CompanyUsers> users;

    String name;
}
