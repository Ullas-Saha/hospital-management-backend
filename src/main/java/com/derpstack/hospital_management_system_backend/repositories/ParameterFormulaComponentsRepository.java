package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParameterFormulaComponentsRepository extends JpaRepository<ParameterFormulaComponents, FormulaComponentId> {
    List<ParameterFormulaComponents> findFormulaComponentsByParentParameterAndActive(Parameters parameter, Boolean active);
    Optional<ParameterFormulaComponents> findFormulaComponentsByParentParameterAndParameter(Parameters parentParameter, Parameters parameter);
}
