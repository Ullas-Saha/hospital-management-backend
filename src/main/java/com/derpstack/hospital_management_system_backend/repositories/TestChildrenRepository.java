package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.TestChildren;
import com.derpstack.hospital_management_system_backend.entities.TestParameterChildren;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TestChildrenRepository extends JpaRepository<TestChildren, Integer> {
    Page<TestChildren> findTestChildrenByParentOrderBySerialNumberAsc(Tests parent, Pageable pageable);
    Page<TestChildren> findAllByChild_IdInOrderBySerialNumberAsc(List<Integer> child_ids, Pageable pageable);
    List<TestChildren> findTestChildrenByParentAndChild(Tests parent, Tests child);
    List<TestChildren> findTestChildrenByParentAndParameters_Parent(Tests parent, Tests parameters_parent);
    List<TestChildren> findTestChildrenByParent(Tests parent);
    List<TestChildren> findTestChildrenByParentAndActiveTrue(Tests parent);

    @Query("SELECT tc FROM TestChildren tc WHERE tc.parent.department.id = :departmentId AND tc.parent.id NOT IN (SELECT DISTINCT child.id FROM TestChildren)")
    List<TestChildren> findTopMostTestsByDepartmentId(Integer departmentId);

    @Query("SELECT tc FROM TestChildren tc WHERE tc.parent.department.id = :departmentId AND tc.parent.id = :testId")
    List<TestChildren> findTopMostTestsByDepartmentIdAndParentId(Integer departmentId, Integer testId);

    @Query("SELECT CASE WHEN COUNT(tc) > 0 THEN TRUE ELSE FALSE END FROM TestChildren tc WHERE tc.id = :testId AND tc.parent.id IS NULL")
    Boolean findAndCheckIfTestIsTopMost(Integer testId);

    @Query("SELECT tc.parent FROM TestChildren tc GROUP BY tc.parent HAVING COUNT(tc.child) >= 3")
    List<Tests> findFormulaApplicableTests();

    List<TestChildren> findTestChildrenByParentAndParameters_Child(Tests parent, Parameters parameters_child);

    List<TestChildren> findTestChildrenByParentAndParameters(Tests parent, TestParameterChildren parameters);
}
