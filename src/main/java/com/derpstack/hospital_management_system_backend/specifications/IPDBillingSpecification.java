package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.*;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;

public class IPDBillingSpecification {
    public static Specification<IPDBilling> filterByCriteria(
            Companies company,
            Integer admissionId,
            Timestamp startDate,
            Timestamp endDate
    ){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (admissionId != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("ipdAdmission").get("id"), admissionId));
            }

            if (startDate != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.lessThanOrEqualTo(root.get("updatedAt"), endDate));
            }

            predicates = criteriaBuilder.and(
                    predicates,
                    criteriaBuilder.equal(root.get("company").get("id"),company.getId())
            );


            return predicates;
        };
    }
}
