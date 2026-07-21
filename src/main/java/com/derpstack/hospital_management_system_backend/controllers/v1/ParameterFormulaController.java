package com.derpstack.hospital_management_system_backend.controllers.v1;
import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.FormulaCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/formulas/parameter")
@RequiredArgsConstructor
@Tag(name = "Formulas related endpoints", description = "Endpoints used to manage formulas")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParameterFormulaController {
    ParameterChildrenRepository parameterChildrenRepository;
    ParameterRepository parameterRepository;
    ParameterFormulaComponentsRepository parameterFormulaComponentsRepository;
    ParametersFormulasRepository parametersFormulasRepository;

    @GetMapping("/applicable")
    @Operation(description = "Get all applicable parameters")
    public ResponseEntity<?> getApplicableParameters() {
        List<Parameters> applicableTests = parameterChildrenRepository.findFormulaApplicableParameters();
        return ResponseEntity.ok(applicableTests.stream().map(ParameterInfoDTO::fromParameter).toList());
    }

    @GetMapping("/{parameterId}/components")
    @Operation(description = "Get all parameter components under a test")
    public ResponseEntity<?> getParameterComponents(@PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();

        List<ParameterFormulaComponents> formulaComponents = parameterFormulaComponentsRepository.findFormulaComponentsByParentParameterAndActive(parameter, true);

        List<ParameterFormulaComponentInfoDTO> formulaComponentInfoDTOs = formulaComponents.stream()
                .map(x -> ParameterFormulaComponentInfoDTO.fromFormulaComponent(ParameterInfoDTO.fromParameter(x.getParameter()), x))
                .toList();
        return ResponseEntity.ok(formulaComponentInfoDTOs);
    }

    @PostMapping("/{parameterId}")
    @Operation(description = "Create a formula under a test")
    public ResponseEntity<?> createParameterFormula(@RequestBody FormulaCreationRequest request, @PathVariable Integer parameterId) {
        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();

        ParameterFormulas formula = ParameterFormulas.builder()
                .parameters(parameter)
                .name(request.getName())
                .active(true)
                .build();

        parametersFormulasRepository.save(formula);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{parameterId}")
    @Operation(description = "Get all parameters under a test")
    public ResponseEntity<?> getParameterFormulas(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer parameterId) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Parameters parameter = parameterRepository.findById(parameterId).orElseThrow();
        List<ParameterFormulas> parameterFormulas = parametersFormulasRepository.findFormulasByParameters(parameter, PageRequest.of(offset, limit)).getContent();
        return ResponseEntity.ok(parameterFormulas.stream().map(x -> FormulaInfoDTO.builder().id(x.getId()).name(x.getName()).active(x.getActive()).build()).toList());
    }

    @DeleteMapping("/{parameterId}")
    @Operation(description = "Delete a formula")
    public ResponseEntity<?> deleteFormula(@PathVariable Integer parameterId) {
        parametersFormulasRepository.deleteById(parameterId);
        return ResponseEntity.ok().build();
    }
}
