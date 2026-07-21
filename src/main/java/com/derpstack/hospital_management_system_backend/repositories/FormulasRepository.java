package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Formulas;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FormulasRepository extends JpaRepository<Formulas, Integer> {

    Page<Formulas> findFormulasByTest(Tests test, Pageable pageable);

    Boolean existsFormulasByTest(Tests test);

    List<Formulas> findFormulasByTest(Tests test);
    Optional<Formulas> findFormulasByTestAndLhs(Tests test, String lhs);

    List<Formulas> findFormulasByTestAndNameStartingWith(Tests test, String name);

    void deleteByTest(Tests test);

    Optional<Formulas> findByLhsAndTest(String lhs, Tests test);
}
