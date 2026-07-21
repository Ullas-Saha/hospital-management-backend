package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "phlebotomists")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Phlebotomists {
    @Id
    @GeneratedValue
    Integer id;

    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    CompanyUsers companyUser;
}
