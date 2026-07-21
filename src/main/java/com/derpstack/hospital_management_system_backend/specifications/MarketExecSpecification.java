package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.MarketExec;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.util.List;

public class MarketExecSpecification {
    public static Specification<MarketExec> filterByCriteria(
            String name, String phone, String email, String address, Companies company){
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (name != null && !name.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            if (phone != null && !phone.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("phone")), "%" + phone.toLowerCase() + "%"));
            }

            if (email != null && !email.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            }

            if (address != null && !address.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), "%" + address.toLowerCase() + "%"));
            }

            if (company != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company"), company));
            }

            return predicates;
        };
    }
}
