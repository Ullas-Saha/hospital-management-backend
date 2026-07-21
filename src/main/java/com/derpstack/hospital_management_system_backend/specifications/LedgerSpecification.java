
package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Ledger;
import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;
import com.derpstack.hospital_management_system_backend.entities.LedgerTransactions;
import com.derpstack.hospital_management_system_backend.enums.LedgerType;
import org.springframework.data.jpa.domain.Specification;

public class LedgerSpecification {
    public static Specification<Ledger> filterByCriteria(
            String name, LedgerGroup ledgerGroup, LedgerType ledgerType, Companies company){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (name != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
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
