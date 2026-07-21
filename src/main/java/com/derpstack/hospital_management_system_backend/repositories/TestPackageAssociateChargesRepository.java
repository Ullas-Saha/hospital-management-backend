package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.TestPackage;
import com.derpstack.hospital_management_system_backend.entities.TestPackageAssociateCharges;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TestPackageAssociateChargesRepository extends JpaRepository<TestPackageAssociateCharges, Integer> {
    void deleteByTestPackageIdAndAssociatesId(Integer testPackageId, Integer associateId);
    void deleteByTestPackageId(Integer packageId);
    Page<TestPackageAssociateCharges> findAllByTestPackageId(Integer testPackageId, Pageable pageable);
    Page<TestPackageAssociateCharges> findAllByAssociatesId(Integer associateId, Pageable pageable);
    Optional<TestPackageAssociateCharges> findByTestPackageIdAndAssociatesId(Integer packageId, Integer associateId);

    Boolean existsByTestPackageAndAssociates(TestPackage testPackage, Associates associates);
}
