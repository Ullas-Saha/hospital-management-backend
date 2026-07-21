package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import com.derpstack.hospital_management_system_backend.repositories.BookingRecordTestsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestsRepository;
import com.derpstack.hospital_management_system_backend.specifications.BookingRecordTestsSpecification;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class BookingRecordTestsService {
    BookingRecordTestsRepository repository;
    TestsRepository testsRepository;

    public List<BookingRecordTests> getFilteredTests(
            TestBookings record, Integer testId, Boolean sampleCollected, Boolean receivedByLab, Boolean entryDone, Boolean worksheetGenerated, Boolean verified, Boolean approved,
            Integer departmentId) {

        Tests test = testId == null ? null : testsRepository.findById(testId).orElse(null);
        Specification<BookingRecordTests> spec = BookingRecordTestsSpecification.filterByCriteria(
                record, test, sampleCollected, receivedByLab, verified, approved, entryDone, worksheetGenerated,  departmentId);

        return repository.findAll(spec);
    }
}
