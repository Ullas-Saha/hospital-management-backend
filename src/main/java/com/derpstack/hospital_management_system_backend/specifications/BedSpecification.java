package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import org.springframework.data.jpa.domain.Specification;

public class BedSpecification {
    public static Specification<Bed> filterByCriteria(
            String bedNo, Boolean active, Boolean isOccupied, Companies company
    ){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (bedNo != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("bedNumber"),bedNo));
            }

            if (active != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("active"),active));
            }

            if (isOccupied != null) {
                predicates = criteriaBuilder.and(predicates,criteriaBuilder.equal(root.get("isOccupied"),isOccupied));
            }

            predicates = criteriaBuilder.and(
                    predicates,
                    criteriaBuilder.equal(root.get("ward").get("floor").get("company").get("id"),company.getId())
            );


            return predicates;
        };
    }
}
