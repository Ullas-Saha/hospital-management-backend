package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.FormulaComponentId;
import com.derpstack.hospital_management_system_backend.entities.FormulaComponents;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FormulaComponentsRepository extends JpaRepository<FormulaComponents, FormulaComponentId> {
    List<FormulaComponents> findFormulaComponentsByParentTestAndTest_Active(Tests test, Boolean active);
    Optional<FormulaComponents> findFormulaComponentsByParentTestAndTest(Tests parentTest, Tests test);


    @Query("SELECT fc FROM FormulaComponents fc " +
            "WHERE fc.parentTest = :parentTest " +
            "AND fc.active = true " +
            "AND fc.test.active = true " +
            "AND fc.parentTest.active = true")
    List<FormulaComponents> findFormulaComponentsByParentTest(
            @Param("parentTest") Tests parentTest
    );

    @Query("SELECT fc FROM FormulaComponents fc " +
            "WHERE fc.parentTest = :parentTest " +
            "AND fc.active = :active " +
            "AND fc.test.active = true " +
            "AND fc.parentTest.active = true " +
            "AND NOT EXISTS (SELECT tc FROM TestChildren tc " +
            "WHERE tc.parent = fc.parentTest AND tc.child = fc.test AND tc.active = false)")
    List<FormulaComponents> findFormulaComponentsByParentTestAndTest_ActiveAndParentTest_ActiveTrue(
            @Param("parentTest") Tests parentTest,
            @Param("active") Boolean active
    );
}
