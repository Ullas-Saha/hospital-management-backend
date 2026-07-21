package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Referrals;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;

public class ReferralsSpecification {
    public static Specification<Referrals> filterByCriteria(
            Integer associateId, Integer doctorId, Timestamp start, Timestamp end, Integer companyId){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (associateId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("associate").get("id"), associateId));
            }

            if (doctorId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("doctor").get("id"), doctorId));
            }

            if (start != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), start));
            }

            if (end != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.lessThanOrEqualTo(root.get("updatedAt"), end));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

            return predicates;
        };
    }
}
