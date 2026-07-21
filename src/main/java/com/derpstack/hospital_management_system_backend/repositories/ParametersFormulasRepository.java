package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Formulas;
import com.derpstack.hospital_management_system_backend.entities.ParameterFormulas;
import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParametersFormulasRepository extends JpaRepository<ParameterFormulas, Integer> {

    Page<ParameterFormulas> findFormulasByParameters(Parameters parameter, Pageable pageable);

    Boolean existsFormulasByParameters(Parameters parameter);

    List<ParameterFormulas> findFormulasByParameters(Parameters parameter);

    List<ParameterFormulas> findFormulasByParametersAndNameStartingWith(Parameters parameter, String name);

    void deleteByParameters(Parameters parameters);
}
