package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.TestParameterChildren;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TestParameterChildrenRepository extends JpaRepository<TestParameterChildren, Integer> {
    Page<TestParameterChildren> findTestParameterChildrenByParentOrderBySerialNumberAsc(Tests parent, Pageable pageable);
    Page<TestParameterChildren> findAllByChild_IdInOrderBySerialNumberAsc(List<Integer> child_ids, Pageable pageable);
    List<TestParameterChildren> findTestParameterChildrenByParentAndChild(Tests parent, Parameters child);
    List<TestParameterChildren> findTestParameterChildrenByParent(Tests parent);
}
