package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.repositories.AssociatesRepository;
import com.derpstack.hospital_management_system_backend.repositories.CompanyRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingsRepository;
import com.derpstack.hospital_management_system_backend.specifications.TestBookingsSpecification;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class TestBookingsService {
    AssociatesRepository associatesRepository;
    private final CompanyRepository companyRepository;
    private final TestBookingsRepository testBookingsRepository;

    public Page<TestBookings> getFilteredTests(
            List<Integer> recordIds, String bookingId, Integer companyId, Integer associateId, Double totalAmount, Double dueAmount, Double receivedAmount,
            Timestamp startDate, Timestamp endDate, Integer limit, Integer offset) {

        Specification<TestBookings> spec = TestBookingsSpecification.filterByCriteria(
                recordIds,
                bookingId,
                companyId == null ? null : companyRepository.findById(companyId).orElseThrow(),
                associateId == null ? null : associatesRepository.findById(associateId).orElse(null),
                totalAmount,
                dueAmount,
                receivedAmount,
                startDate,
                endDate
        );

        return testBookingsRepository.findAll(spec, PageRequest.of(offset, limit, Sort.by("id").descending()));
    }
}
