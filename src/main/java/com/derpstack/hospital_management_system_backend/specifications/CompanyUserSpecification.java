package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import com.derpstack.hospital_management_system_backend.entities.UserPass;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.util.List;

public class CompanyUserSpecification {
    public static Specification<CompanyUsers> filterByCriteria(
            String username, Integer companyId, Boolean active) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (username != null && !username.isEmpty()) {
                Join<CompanyUsers, UserPass> userPassJoin = root.join("id", JoinType.LEFT);
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(userPassJoin.get("username")), "%" + username.toLowerCase() + "%"));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("active"), active));
            }

            return predicates;
        };
    }
}
