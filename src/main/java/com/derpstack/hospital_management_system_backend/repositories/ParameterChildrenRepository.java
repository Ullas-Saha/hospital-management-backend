package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.ParameterChildren;
import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ParameterChildrenRepository extends JpaRepository<ParameterChildren, Integer> {
    List<ParameterChildren> findParameterChildrenByParentAndChild(Parameters parentId, Parameters childId);
    List<ParameterChildren> findParameterChildrenByParent(Parameters parent);

    @Query("SELECT tc FROM ParameterChildren tc WHERE tc.parent.subDepartment.id = :departmentId AND tc.parent.id NOT IN (SELECT DISTINCT child.id FROM ParameterChildren)")
    List<ParameterChildren> findTopMostParametersByDepartmentId(Integer departmentId);

    @Query("SELECT tc FROM ParameterChildren tc WHERE tc.parent.subDepartment.id = :departmentId AND tc.parent.id = :parameterId")
    List<ParameterChildren> findTopMostParametersByDepartmentIdAndParameterId(Integer departmentId, Integer parameterId);

    @Query("SELECT tc.parent FROM ParameterChildren tc GROUP BY tc.parent HAVING COUNT(tc.child) >= 3")
    List<Parameters> findFormulaApplicableParameters();
}
