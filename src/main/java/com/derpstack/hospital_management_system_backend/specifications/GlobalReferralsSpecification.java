package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.GlobalReferrals;
import com.derpstack.hospital_management_system_backend.entities.MarketExec;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import org.springframework.data.jpa.domain.Specification;

public class GlobalReferralsSpecification {
    public static Specification<GlobalReferrals> filterByCriteria(
            MarketExecType marketExecType, ReferralType referralType, Companies companies){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (marketExecType != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("marketExecType"), marketExecType));
            }

            if (referralType != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("referralType"), referralType));
            }

            if (companies != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company"), companies));
            }

            return predicates;
        };
    }
}
