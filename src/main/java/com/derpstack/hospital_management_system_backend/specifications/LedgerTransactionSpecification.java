package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.dto.LedgerTransactionDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.LedgerType;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import org.springframework.data.jpa.domain.Specification;

public class LedgerTransactionSpecification {
    public static Specification<LedgerTransactions> filterByCriteria(
            Ledger ledger, LedgerGroup ledgerGroup, Companies company, LedgerType ledgerType){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (ledger != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("ledger"), ledger));
            }

            if (ledgerGroup != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("ledgerGroup"), ledgerGroup));
            }

            if (company != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company"), company));
            }

            if (ledgerType != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("ledger").get("type"), ledgerType));
            }

            return predicates;
        };
    }
}
