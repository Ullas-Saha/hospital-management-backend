package com.derpstack.hospital_management_system_backend.specifications;

import com.derpstack.hospital_management_system_backend.entities.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportEntriesSpecification {

    public static Specification<ReportEntries> filterByCriteria(
            List<Integer> entryIds, Companies company, Associates associate, Integer departmentId,
            Timestamp startDate, Timestamp endDate) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (entryIds != null && !entryIds.isEmpty()) {
                predicates.add(root.get("id").in(entryIds));
            }

            if (company != null) {
                Join<ReportEntries, CompanyUsers> companyUsersJoin = root.join("enteredBy");
                Join<CompanyUsers, Companies> companiesJoin = companyUsersJoin.join("company");
                predicates.add(criteriaBuilder.equal(companiesJoin.get("id"), company.getId()));
            }

            if (associate != null) {
                Join<ReportEntries, TestBookings> receptionRecordsJoin = root.join("record");
                predicates.add(criteriaBuilder.equal(receptionRecordsJoin.get("associate"), associate));
            }

            if (departmentId != null) {
                // Join with 'test' entity and filter by 'departmentId'
                Join<ReportEntries, Tests> testJoin = root.join("parent");
                Join<Tests, Departments> departmentJoin = testJoin.join("department");
                predicates.add(criteriaBuilder.equal(departmentJoin.get("id"), departmentId));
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