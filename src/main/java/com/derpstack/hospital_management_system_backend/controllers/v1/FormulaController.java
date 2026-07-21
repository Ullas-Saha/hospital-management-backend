package com.derpstack.hospital_management_system_backend.controllers.v1;
import com.derpstack.hospital_management_system_backend.dto.FormulaComponentInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.FormulaInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.TestInfoDTO;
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

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/formulas")
@RequiredArgsConstructor
@Tag(name = "Formulas related endpoints", description = "Endpoints used to manage formulas")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FormulaController {
    TestsRepository testsRepository;
    FormulasRepository formulasRepository;
    FormulaComponentsRepository formulaComponentsRepository;
    TestChildrenRepository testChildrenRepository;
    PatientExplanatoryNotesRepository patientExplanatoryNotesRepository;
    TestPatientInstructionsRepository testPatientInstructionsRepository;
    TestSampleDetailsRepository testSampleDetailsRepository;
    TestMachineDetailsRepository testMachineDetailsRepository;

    @GetMapping("/applicable")
    @Operation(description = "Get all applicable tests")
    public ResponseEntity<?> getApplicableTests() {
        List<Tests> applicableTests = testChildrenRepository.findFormulaApplicableTests();
        return ResponseEntity.ok(applicableTests.stream().map(x -> TestInfoDTOFromTestElements(x, null)).toList());
    }

    @GetMapping("/{testId}/components")
    @Operation(description = "Get all formula components under a test")
    public ResponseEntity<?> getComponents(@PathVariable Integer testId) {
        Tests test = testsRepository.findById(testId).orElseThrow();

        List<FormulaComponents> formulaComponents = new ArrayList<>(formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(test, true));
        List<FormulaComponents> newList = new ArrayList<>();
        for (FormulaComponents component : formulaComponents) {
            List<FormulaComponents> subComponents =  formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(component.getTest(), true);
            if (subComponents.isEmpty()) {
                newList.add(component);
            }
        }
//        List<FormulaComponents> toAdd = new ArrayList<>();

//        for (FormulaComponents component : formulaComponents) {
//            List<FormulaComponents> l1Components = formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(component.getTest(), true);
//            toAdd.addAll(l1Components);
//
//            for (FormulaComponents l1Component : l1Components) {
//                List<FormulaComponents> l2Components = formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(l1Component.getTest(), true);
//                toAdd.addAll(l2Components);
//            }
//        }
//        formulaComponents.addAll(toAdd);

        List<FormulaComponentInfoDTO> formulaComponentInfoDTOs = newList.stream()
                .map(x -> FormulaComponentInfoDTO.fromFormulaComponent(TestInfoDTOFromTestElements(x.getTest(), null), x))
                .toList();
        return ResponseEntity.ok(formulaComponentInfoDTOs);
    }

    @PostMapping("/{testId}")
    @Operation(description = "Create a formula under a test")
    public ResponseEntity<?> createFormula(@RequestBody FormulaCreationRequest request, @PathVariable Integer testId) {
        Tests test = testsRepository.findById(testId).orElseThrow();
        String[] formulaComponents = request.getName().split("=");

        if (formulaComponents.length < 2) {
            return ResponseEntity.badRequest().body("Formula must contain at least two components.");
        }

        Formulas formula = Formulas.builder()
                .test(test)
                .name(request.getName())
                .lhs(formulaComponents[0].trim())
                .rhs(formulaComponents[1].trim())
                .active(true)
                .build();

        formulasRepository.save(formula);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{testId}")
    @Operation(description = "Get all formulas under a test")
    public ResponseEntity<?> getFormulas(@Param("limit") Integer limit, @Param("offset") Integer offset, @PathVariable Integer testId) {
        if (limit == null || limit < 0) {
            limit = 10;
        }

        if (offset == null || offset < 0) {
            offset = 0;
        }

        Tests test = testsRepository.findById(testId).orElseThrow();
        List<Formulas> formulas = formulasRepository.findFormulasByTest(test, PageRequest.of(offset, limit)).getContent();
        return ResponseEntity.ok(formulas.stream().map(x -> FormulaInfoDTO.builder().id(x.getId()).name("%s=%s".formatted(x.getLhs(), x.getRhs())).active(x.getActive()).build()).toList());
    }

    @DeleteMapping("/{formulaId}")
    @Operation(description = "Delete a formula")
    public ResponseEntity<?> deleteFormula(@PathVariable Integer formulaId) {
        formulasRepository.deleteById(formulaId);
        return ResponseEntity.ok().build();
    }

    private TestInfoDTO TestInfoDTOFromTestElements(Tests test, Integer serialNumber) {
        List<PatientExplanatoryNotes> notes = patientExplanatoryNotesRepository.findAllByTest(test);
        List<TestPatientInstructions> instructions = testPatientInstructionsRepository.findByTest(test);
        List<TestSampleDetails> sampleDetails = testSampleDetailsRepository.findByTest(test);
        List<TestMachineDetails> machineDetails = testMachineDetailsRepository.findByTest(test);

        return TestInfoDTO.fromTests(test, serialNumber, notes, instructions, sampleDetails, machineDetails, null, null);
    }

    private List<FormulaComponents> getAllFormulaComponents(Tests test) {
        List<FormulaComponents> formulaComponents = formulaComponentsRepository.findFormulaComponentsByParentTestAndTest_Active(test, true);
        List<FormulaComponents> allComponents = new ArrayList<>(formulaComponents);

        for (FormulaComponents component : formulaComponents) {
            allComponents.addAll(getAllFormulaComponents(component.getTest()));
        }

        return allComponents;
    }
}
