package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.util.List;

public class ParametersSpecification {
    public static Specification<Parameters> filterByCriteria(
            String parameterName, Boolean active, Integer companyId, Integer subDepartment, List<Integer> excludeIds) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (parameterName != null && !parameterName.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("parameterName")), "%" + parameterName.toLowerCase() + "%"));
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("active"), active));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

//            if (hasCharges != null) {
//                var testChargesJoin = root.join("testCharges", JoinType.LEFT);
//                if (hasCharges) {
//                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.isNotNull(testChargesJoin.get("id")));
//
//                } else {
//                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.isNull(testChargesJoin.get("id")));
//                }
//            }

            if (subDepartment != null) {
                var subDepartmentJoin = root.join("subDepartment", JoinType.LEFT);
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(subDepartmentJoin.get("id"), subDepartment));
            }

            if (excludeIds != null && !excludeIds.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, root.get("id").in(excludeIds).not());
            }

            return predicates;
        };
    }
}
