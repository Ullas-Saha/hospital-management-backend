package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.TestCharges;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TestChargesRepository extends JpaRepository<TestCharges, Integer>, JpaSpecificationExecutor<TestCharges> {
    List<TestCharges> findTestChargesByTests_Id(Integer testId);
    List<TestCharges> findTestChargesByTests_IdAndAssociate(Integer testId, Associates associate);
    Page<TestCharges> findTestChargesByAssociate(Associates associate, Pageable pageable);
    Optional<TestCharges> findByAssociateAndTests(Associates associate, Tests tests);
    boolean existsByAssociateAndTests(Associates associate, Tests tests);
}
