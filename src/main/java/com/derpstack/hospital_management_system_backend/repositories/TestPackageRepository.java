package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestPackageRepository extends JpaRepository<TestPackage, Integer> {

    Page<TestPackage> findByActive(Boolean active, Pageable pageable);
    List<TestPackage> findByIdIn(List<Integer> ids);
}
