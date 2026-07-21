package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.PermissionGroups;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class PermissionGroupsSpecification {
    public static Specification<PermissionGroups> filterByCriteria(
            String groupName, Integer companyId, List<Integer> excludeIds, List<Integer> userIds) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (groupName != null && !groupName.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + groupName.toLowerCase() + "%"));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

            if (excludeIds != null && !excludeIds.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, root.get("id").in(excludeIds).not());
            }

            if (userIds != null && !userIds.isEmpty()) {
                var usersJoin = root.join("users", JoinType.LEFT);
                predicates = criteriaBuilder.and(predicates, usersJoin.get("id").in(userIds));
            }
            return predicates;
        };
    }
}
