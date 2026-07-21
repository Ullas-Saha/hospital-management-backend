package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestBookingsSpecification {

    public static Specification<TestBookings> filterByCriteria(
            List<Integer> recordIds, String bookingId, Companies company, Associates associate, Double totalAmount, Double dueAmount, Double receivedAmount,
            Timestamp startDate, Timestamp endDate) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (company != null) {
                predicates.add(criteriaBuilder.equal(root.get("company"), company));
            }

            if (recordIds != null && !recordIds.isEmpty()) {
                predicates.add(root.get("id").in(recordIds));
            }

            if (bookingId != null && !bookingId.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("bookingId"), bookingId));
            }

            if (associate != null) {
                predicates.add(criteriaBuilder.equal(root.get("associate"), associate));
            }

            if (totalAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalAmount"), totalAmount));
            }

            if (dueAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dueAmount"), dueAmount));
            }

            if (receivedAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("receivedAmount"), receivedAmount));
            }

            if (startDate != null || endDate != null) {

                if (startDate != null) {
                    predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
                }

                if (endDate != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
                }
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}