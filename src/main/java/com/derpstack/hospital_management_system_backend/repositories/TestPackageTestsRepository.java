package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.entities.TestPackage;
import com.derpstack.hospital_management_system_backend.entities.TestPackageTests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface TestPackageTestsRepository extends JpaRepository<TestPackageTests, Integer>, JpaSpecificationExecutor<TestPackageTests> {
    void deleteByTestPackageIdAndTestId(Integer packageId,Integer testId);
    Optional<TestPackageTests> findByTestPackageIdAndTestId(Integer packageId, Integer testId);
    Page<TestPackageTests> findByTestPackageAndActive(TestPackage testPackage, Boolean active, Pageable pageable);

}
