package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class PatientsSpecification {
    public static Specification<Patients> filterByCriteria(
            String regId, Integer companyId, String code, String name, String gender, String address, String phone, String email, String dob, Integer age, Integer month, Integer day, String mobileBelongsTo, String mobileBelongsToName) {
        return (root, query, criteriaBuilder) -> {
            var predicates = criteriaBuilder.conjunction();

            if (regId != null && !regId.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("regId")), "%" + regId.toLowerCase() + "%"));
            }

            if (companyId != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }

            if (code != null && !code.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("code")), "%" + code.toLowerCase() + "%"));
            }

            if (name != null && !name.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            if (gender != null && !gender.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("gender"), gender));
            }

            if (address != null && !address.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("address")), "%" + address.toLowerCase() + "%"));
            }

            if (phone != null && !phone.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("phone"), phone));
            }

            if (email != null && !email.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("email"), email));
            }

            if (dob != null && !dob.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("dob"), dob));
            }

            if (age != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("age"), age));
            }
            if (month != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("month"), month));
            }
            if (day != null) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.equal(root.get("day"), day));
            }

            if (mobileBelongsTo != null && !mobileBelongsTo.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("mobileBelongsTo")), "%" + mobileBelongsTo.toLowerCase() + "%"));
            }

            if (mobileBelongsToName != null && !mobileBelongsToName.isEmpty()) {
                predicates = criteriaBuilder.and(predicates, criteriaBuilder.like(criteriaBuilder.lower(root.get("mobileBelongsToName")), "%" + mobileBelongsToName.toLowerCase() + "%"));
            }
            return predicates;
        };
    }
}
