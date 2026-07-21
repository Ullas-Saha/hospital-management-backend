package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Tests;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.util.List;

public class TestsSpecification {
    public static Specification<Tests> filterByCriteria(
            String testName, Boolean active, Boolean isPackageTest, Timestamp startDate, Timestamp endDate, Integer companyId, Boolean hasCharges, Integer departmentId, Integer subDepartment, List<Integer> excludeIds) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (testName != null && !testName.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("serviceName")), "%" + testName.toLowerCase() + "%"));
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("active"), active));
            }

            if (isPackageTest != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("isPackageTest"), isPackageTest));
            }

            if (startDate != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.lessThanOrEqualTo(root.get("updatedAt"), endDate));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

            if (hasCharges != null) {
                var testChargesJoin = root.join("testCharges", JoinType.LEFT);
                if (hasCharges) {
                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.isNotNull(testChargesJoin.get("id")));

                } else {
                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.isNull(testChargesJoin.get("id")));
                }
            }

            if (subDepartment != null) {
                var subDepartmentJoin = root.join("department", JoinType.LEFT);
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(subDepartmentJoin.get("id"), subDepartment));
            }

            if (excludeIds != null && !excludeIds.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, root.get("id").in(excludeIds).not());
            }

            if (departmentId != null) {
                var departmentJoin = root.join("department", JoinType.LEFT);
                var parentDepartmentJoin = departmentJoin.join("parent", JoinType.LEFT);
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(parentDepartmentJoin.get("id"), departmentId));
            }

            return predicates;
        };
    }
}
