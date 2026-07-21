package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "signatures")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Signatures {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String signature;
    @ManyToOne
    Companies company;

    @Setter
    @ColumnDefault("true")
    Boolean active;
}
