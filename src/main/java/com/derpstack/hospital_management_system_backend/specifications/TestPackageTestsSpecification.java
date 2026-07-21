package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class TestPackageTestsSpecification {
    public static Specification<TestPackageTests> filterByCriteria(TestPackage testPackage, Boolean mappingActive) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (testPackage != null) {
                predicates.add(criteriaBuilder.equal(root.get("testPackage"), testPackage));
            }

            if (mappingActive != null) {
                predicates.add(criteriaBuilder.equal(root.get("active"), mappingActive));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
