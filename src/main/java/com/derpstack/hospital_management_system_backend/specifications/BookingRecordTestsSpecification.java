package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.Departments;
import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

public class BookingRecordTestsSpecification {

    public static Specification<BookingRecordTests> filterByCriteria(
            TestBookings record, Tests test, Boolean sampleCollected, Boolean receivedByLab, Boolean verified,
            Boolean approved, Boolean entryDone, Boolean worksheetGenerated, Integer departmentId) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (record != null) {
                predicates.add(criteriaBuilder.equal(root.get("record"), record));
            }
            if (test != null) {
                predicates.add(criteriaBuilder.equal(root.get("test"), test));
            }
            if (sampleCollected != null) {
                predicates.add(criteriaBuilder.equal(root.get("sampleCollected"), sampleCollected));
            }
            if (receivedByLab != null) {
                predicates.add(criteriaBuilder.equal(root.get("receivedByLab"), receivedByLab));
            }
            if (verified != null) {
                predicates.add(criteriaBuilder.equal(root.get("verified"), verified));
            }
            if (approved != null) {
                predicates.add(criteriaBuilder.equal(root.get("approved"), approved));
            }
            if (entryDone != null) {
                predicates.add(criteriaBuilder.equal(root.get("entryDone"), entryDone));
            }
            if (worksheetGenerated != null) {
                predicates.add(criteriaBuilder.equal(root.get("worksheetGenerated"), worksheetGenerated));
            }
            if (departmentId != null) {
                // Join with 'test' entity and filter by 'departmentId'
                Join<BookingRecordTests, Tests> testJoin = root.join("test");
                Join<Tests, Departments> departmentJoin = testJoin.join("department");
                predicates.add(criteriaBuilder.equal(departmentJoin.get("id"), departmentId));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}