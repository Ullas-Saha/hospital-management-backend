package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.requestmodels.SetEntryValueRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.mapping.Formula;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class FormulaService {
    ReportEntryRepository reportEntryRepository;
    TestBookingTestsRepository testBookingTestsRepository;
    FormulasRepository formulasRepository;
    FormulaComponentsRepository formulaComponentsRepository;
    TestChildrenRepository testChildrenRepository;

    public void applyFormula(List<SetEntryValueRequest> entries) {
        if (entries.isEmpty()) return;
        TestBookings booking = setValuesOfAllProvidedEntries(entries);
        List<ReportEntries> reportEntries = reportEntryRepository.findAllById(entries.stream().map(SetEntryValueRequest::getReportEntryId).toList());
        List<Integer> testIds = reportEntries.stream().map(ReportEntries::getTopMostParent).map(Tests::getId).distinct().toList();
        List<TestBookingTests> mainTests = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking).stream().filter(x -> testIds.contains(x.getTest().getId())).toList();

        for (Tests test : mainTests.stream().map(TestBookingTests::getTest).toList()) {
            applyFormulaForEachTest(booking, test, test, null);
        }
    }

    TestBookings setValuesOfAllProvidedEntries(List<SetEntryValueRequest> entries) {
        List<ReportEntries> entriesToSave = new ArrayList<>();
        for (SetEntryValueRequest entry : entries) {
            Optional<ReportEntries> reportEntry = reportEntryRepository.findById(entry.getReportEntryId());
            if (reportEntry.isPresent()) {
                ReportEntries entryToUpdate = reportEntry.get();
                entryToUpdate.setValue(entry.getValue());
                entriesToSave.add(entryToUpdate);
            }
        }
        reportEntryRepository.saveAll(entriesToSave);
        if (entriesToSave.isEmpty()) throw new IllegalArgumentException("No valid entries provided for update.");
        return entriesToSave.getFirst().getRecord();
    }

    public void applyFormulaForEachTest(TestBookings testBookings, Tests test, Tests parentTest, Formulas givenFormula) {
        List<Formulas> testFormulas = formulasRepository.findFormulasByTest(test);
        List<ReportEntries> reportEntries = reportEntryRepository.findByRecord(testBookings);
        List<FormulaComponents> formulaComponents = formulaComponentsRepository.findFormulaComponentsByParentTest(test);

        for (Formulas formula : testFormulas) {
            if (formula.getLhs().matches("-?\\d+(\\.\\d+)?")) {
                double lhsValue = Double.parseDouble(formula.getLhs());
                double rhsValue = replaceAliasInFormulaAndEvaluateExpression(formula.getRhs(), formulaComponents, reportEntries, testFormulas);

                if (lhsValue != rhsValue) {
                    throw new IllegalArgumentException("LHS value does not match evaluated RHS value for formula: " + formula.getName());
                }
            }
            else {
                FormulaComponents component = formulaComponents.stream()
                        .filter(x -> x.getActive() == true)
                        .filter(c -> c.getAlias().equals(formula.getLhs()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("No component found for alias: " + formula.getLhs()));
                List<ReportEntries> entriesToApplyTo = reportEntries.stream()
                        .filter(e -> e.getTest().getId().equals(component.getTest().getId()))
                        .toList();
                for (ReportEntries entryToApplyTo : entriesToApplyTo) {
                    applyFormulaToReportEntry(entryToApplyTo, formula, formulaComponents, reportEntries, testFormulas);
                }
            }
        }

        List<TestChildren> testChildren = testChildrenRepository.findTestChildrenByParent(test);
        for (TestChildren child : testChildren) {
            applyFormulaForEachTest(testBookings, child.getChild(), test, null);
        }
    }

    public void applySingleFormula(Tests test, Tests parentTest, Formulas givenFormula) {
        List<FormulaComponents> components = formulaComponentsRepository.findFormulaComponentsByParentTest(parentTest)
                .stream()
                .filter(x -> givenFormula.getRhs().contains(x.getAlias())).toList();

        for (FormulaComponents component : components) {
            String alias = component.getAlias();
            Optional<Formulas> formulaForAlias = formulasRepository.findFormulasByTestAndLhs(component.getParentTest(), alias).stream()
                    .findFirst();

            if (formulaForAlias.isEmpty()) {
                throw new IllegalArgumentException("No formula found for alias: %s".formatted(alias));
            } else {
                applySingleFormula(component.getTest(), parentTest, formulaForAlias.get());
            }
        }
    }

    public void applyFormulaToReportEntry(ReportEntries entryToApplyTo, Formulas formula, List<FormulaComponents> components, List<ReportEntries> reportEntries, List<Formulas> availableFormulas) {

        if (formula.getRhs().contains(":")) {
            String simplifiedRatio = replaceAliasInFormulaAndEvaluateRatioExpression(formula.getRhs(), components, reportEntries);
            entryToApplyTo.setValue(simplifiedRatio);
            reportEntryRepository.save(entryToApplyTo);
            return;
        }

        double rhsValue = replaceAliasInFormulaAndEvaluateExpression(formula.getRhs(), components, reportEntries, availableFormulas);

        if (formula.getLhs() != null && formula.getLhs().matches("-?\\d+(\\.\\d+)?")) {
            if (Double.parseDouble(formula.getLhs()) != rhsValue) {
                throw new IllegalArgumentException("LHS value does not match evaluated RHS value for formula: " + formula.getName());
            }

            entryToApplyTo.setValue(entryToApplyTo.getValue());
            reportEntryRepository.save(entryToApplyTo);
        } else if (formula.getLhs() != null && formula.getLhs().matches("[a-zA-Z]+")) {
            String formattedValue;
            if (rhsValue == (long) rhsValue) {
                formattedValue = String.format("%d", (long) rhsValue);
            } else {
                formattedValue = String.format("%.2f", rhsValue);
            }
            entryToApplyTo.setValue(formattedValue);
            reportEntryRepository.save(entryToApplyTo);
        } else {
            throw new IllegalArgumentException("Invalid LHS value in formula: " + formula.getName());
        }
    }

    public double replaceAliasInFormulaAndEvaluateExpression(String rhs, List<FormulaComponents> components, List<ReportEntries> reportEntries, List<Formulas> availableFormulas) {
        for (FormulaComponents component : components) {
            String alias = component.getAlias();
            if (!rhs.contains(alias)) continue;
            Tests test = component.getTest();
            Optional<ReportEntries> entry = reportEntries.stream()
                    .filter(e -> e.getTest().getId().equals(test.getId()))
                    .findFirst();
            if (entry.isEmpty()) {
                throw new IllegalArgumentException("No report entry found for test: %s with alias: %s".formatted(test.getServiceName() == null ? "null" : test.getServiceName(), alias));
            }

            if (entry.get().getValue() == null || entry.get().getValue().isEmpty()) {
                Optional<Formulas> formulaForAlias = availableFormulas.stream()
                        .filter(f -> f.getLhs().equals(alias) && f.getTest().getId().equals(component.getParentTest().getId()))
                        .findFirst();
                if (formulaForAlias.isEmpty()) {
                    throw new IllegalArgumentException("No formula found for alias: %s".formatted(alias));
                } else {
                    applyFormulaToReportEntry(entry.get(), formulaForAlias.get(), components, reportEntries, availableFormulas);
                }
            }
            rhs = rhs.replace(alias, entry.get().getValue());
        }

        // Evaluate the RHS expression
        try {
            return new SpelExpressionParser()
                    .parseExpression(rhs)
                    .getValue(Double.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error evaluating expression: " + rhs, e);
        }
    }

    String replaceAliasInFormulaAndEvaluateRatioExpression(String rhs, List<FormulaComponents> components, List<ReportEntries> reportEntries) {
        for (FormulaComponents component : components) {
            String alias = component.getAlias();
            if (!rhs.contains(alias)) continue;
            Tests test = component.getTest();
            Optional<ReportEntries> entry = reportEntries.stream()
                    .filter(e -> e.getTest().equals(test))
                    .findFirst();
            if (entry.isEmpty())
                throw new IllegalArgumentException("No report entry found for test: %s with alias: %s".formatted(test.getServiceName() == null ? "null" : test.getServiceName(), alias));
            rhs = rhs.replace(alias, entry.get().getValue());
        }

        // Parse and calculate the ratio
        String[] parts = rhs.split(":");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid ratio format. Expected format: 'a:b' or 'a:b:c:...'");
        }

// Find GCD of all parts to simplify the ratio
        long gcd = Long.parseLong(parts[0].trim());
        for (int i = 1; i < parts.length; i++) {
            gcd = findGCD(gcd, Long.parseLong(parts[i].trim()));
        }

// Simplify the ratio by dividing each part by GCD
        StringBuilder simplifiedRatio = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            long simplifiedPart = Long.parseLong(parts[i].trim()) / gcd;
            simplifiedRatio.append(simplifiedPart);
            if (i < parts.length - 1) {
                simplifiedRatio.append(":");
            }
        }

        return simplifiedRatio.toString();
    }

    private long findGCD(long a, long b) {
        if (b == 0) {
            return a;
        }
        return findGCD(b, a % b);
    }
}

