package com.derpstack.hospital_management_system_backend.entities;

import com.derpstack.hospital_management_system_backend.enums.LedgerType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "ledger")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Ledger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @Enumerated
    LedgerType type;

    String name;

    @ManyToOne
    Companies company;

    @ManyToOne
    LedgerGroup ledgerGroup;
}
