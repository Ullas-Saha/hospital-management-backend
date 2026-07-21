package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.TestCharges;
import org.springframework.data.jpa.domain.Specification;

public class TestChargeSpecification {
    public static Specification<TestCharges> filterByCriteria(Integer associateId, String testName, Boolean active) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();
            if (testName != null && !testName.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("tests").get("name")), "%" + testName.toLowerCase() + "%"));
            }
            if (associateId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("associate").get("id"), associateId));
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("tests").get("active"), active));
            }

            return predicates;
        };
    }
}
