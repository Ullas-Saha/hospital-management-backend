package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;

public class AdmissionSpecification {
    public static Specification<IPDAdmission> filterByCriteria(
            String mixedSearch,Boolean active, Boolean discharged, Timestamp startDate, Timestamp endDate, Companies company
    ){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (mixedSearch != null && !mixedSearch.isEmpty()) {
                if (mixedSearch.startsWith("ADM")) {
                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("admissionId"), mixedSearch));
                } else if (mixedSearch.matches("^\\d+$")) {
                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("id"), Integer.parseInt(mixedSearch)));
                } else {
                    predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("patient").get("name")), "%" + mixedSearch.toLowerCase() + "%"));
                }
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("active"),active));
            }

            if (discharged != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("discharged"),discharged));
            }

            if (startDate != null || endDate != null) {

                if (startDate != null) {
                    criteriaBuilder.and(predicates, criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
                }

                if (endDate != null) {
                    criteriaBuilder.and(predicates, criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
                }
            }
            if (company != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), company.getId()));
            }

            return predicates;
        };
    }
}
