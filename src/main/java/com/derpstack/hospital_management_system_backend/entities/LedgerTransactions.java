package com.derpstack.hospital_management_system_backend.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "ledger_transactions")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LedgerTransactions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    @ManyToOne
    Ledger ledger;

    @ManyToOne
    LedgerGroup ledgerGroup;

    Double amount;

    String reason;

    @ManyToOne
    CompanyUsers paidBy;

    String paymentMode;

    String transactionID;

    @ManyToOne
    Companies company;

    @CreationTimestamp
    Timestamp createdAt;
}
