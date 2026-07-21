package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.ReportEntryTree;
import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.dto.testbooking.TestBookingRemarkDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.helper.TestTreeBuilder;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ReportDataGroupResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ReportDataResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ReportDoctorApprovalResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingRemarksRepository;
import com.derpstack.hospital_management_system_backend.service.FormulaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(
        name = "Report Related Endpoints",
        description = "Endpoints used to create and get report entries"
)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReportController {
    TestChargesRepository testChargesRepository;
    ReportEntryRepository reportEntryRepository;
    FormulaComponentsRepository formulaComponentsRepository;
    FormulasRepository formulasRepository;
    ReportParameterEntriesRepository reportParameterEntriesRepository;
    ParameterFormulaComponentsRepository parameterFormulaComponentsRepository;
    ParametersFormulasRepository parametersFormulasRepository;
    TestBookingsRepository testBookingsRepository;
    CompanyUserRepository companyUserRepository;
    TestChildrenRepository testChildrenRepository;
    TestTreeBuilder testTreeBuilder;
    TestBookingRemarksRepository testBookingRemarksRepository;
    BookingRecordTestsRepository bookingRecordTestsRepository;
    TestSampleDetailsRepository testSampleDetailsRepository;
    PatientExplanatoryNotesRepository patientExplanatoryNotesRepository;
    DoctorApprovalRepository doctorApprovalRepository;
    DoctorAssignRepository doctorAssignRepository;
    private final CancelledTestBookingTestsRepository cancelledTestBookingTestsRepository;
    private final TestBookingPaymentsRepository testBookingPaymentsRepository;
    FormulaService formulaService;

    @PostMapping("/draft")
    @Tag(name = "Add or remove Report Draft", description = "Add a new report draft")
    ResponseEntity<?> addEntriesToDraft(@RequestBody SetEntryDraftValueRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        ReportEntries reportEntry = reportEntryRepository.findById(request.getReportEntryId()).orElseThrow();
        reportEntry.setDraft(request.getDraft());
        reportEntry.setEnteredBy(user);
        reportEntryRepository.save(reportEntry);
        return ResponseEntity.ok("Draft updated");

    }

    @PostMapping("/entry")
    @Tag(name = "Create Report Entry", description = "Create a new report entry")
    ResponseEntity<?> setReportEntries(@RequestBody SetEntryValueCollectionRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        formulaService.applyFormula( request.getEntryValues());
        return ResponseEntity.ok("Set all entries");
    }

    @PostMapping("/entry/preview")
    @Tag(name = "Create Report Entry", description = "Create a new report entry")
    ResponseEntity<?> setReportEntriesPreview(@RequestBody SetEntryValueCollectionRequest request) {
        // Get all unique record IDs from the request
        Set<Integer> recordIds = request.getEntryValues().stream()
                .map(entryValue -> {
                    ReportEntries reportEntry = reportEntryRepository.findById(entryValue.getReportEntryId()).orElseThrow();
                    return reportEntry.getRecord().getId();
                })
                .collect(Collectors.toSet());

        // Load all report entries for the affected records
        Map<Integer, ReportEntries> entriesMap = new HashMap<>();
        for (Integer recordId : recordIds) {
            TestBookings record = testBookingsRepository.findById(recordId).orElseThrow();
            List<ReportEntries> recordEntries = reportEntryRepository
                    .findReportEntriesByRecordAndTestNotInCancelledTests(record);
//            recordEntries.forEach(entry -> entriesMap.put(entry.getId(), cloneReportEntry(entry)));
        }

        // First pass: Apply direct value changes to in-memory entries
        request.getEntryValues().forEach(entryValue -> {
            ReportEntries reportEntry = entriesMap.get(entryValue.getReportEntryId());
            if (reportEntry != null) {
//                updateReportEntryFieldsPreview(reportEntry, entryValue);
            }
        });

        // Second pass: Apply formulas recursively for all affected entries
        Set<Integer> processedTests = new HashSet<>();
        request.getEntryValues().forEach(entryValue -> {
            ReportEntries reportEntry = entriesMap.get(entryValue.getReportEntryId());
            if (reportEntry != null && (entryValue.getValue() != null || entryValue.getFormatValue() != null)) {
//                applyFormulasRecursivelyPreview(reportEntry, request.getEntryValues(), entriesMap, processedTests);
            }
        });

        // Return all modified entries
        return ResponseEntity.ok(entriesMap.values().stream()
                .filter(entry -> request.getEntryValues().stream()
                        .anyMatch(req -> req.getReportEntryId().equals(entry.getId())))
                .collect(Collectors.toList()));
    }

    @PostMapping("/entry/parameter/preview")
    @Tag(name = "Create Parameter Report Entry Preview", description = "Create a new parameter report entry preview")
    ResponseEntity<?> getParameterReportEntriesPreview(Authentication authentication, @RequestBody SetEntryValueCollectionRequest request) {
        List<SingleReportEntryDTO> finalResult = new ArrayList<>();
        List<ReportParameterEntries> entries = new ArrayList<>();
        request.getEntryValues().forEach(entryValue -> {
            ReportParameterEntries reportEntry = reportParameterEntriesRepository.findById(entryValue.getReportEntryId()).orElseThrow();
            if (entryValue.getValue() != null) {
                if (reportEntry.getFormatBasedReport()) {
                    reportEntry.setFormatValue(entryValue.getValue());
                } else {
                    reportEntry.setValue(entryValue.getValue());
                }
            }
            entries.add(reportEntry);
        });
        request.getEntryValues().forEach(entryValue -> {
            ReportParameterEntries reportEntry = entries.stream().filter(x -> Objects.equals(x.getId(), entryValue.getReportEntryId())).findFirst().orElseThrow(() -> new IllegalArgumentException("Report entry not found"));
            if (entryValue.getValue() != null) {
                if (reportEntry.getFormatBasedReport()) {
                    reportEntry.setFormatValue(entryValue.getValue());
                } else {
                    reportEntry.setValue(entryValue.getValue());
                }
            }
            if (entryValue.getImpression() != null) {
                reportEntry.setImpression(entryValue.getImpression());
            }
            if (entryValue.getHide() != null) {
                reportEntry.setHide(entryValue.getHide());
            }
            if (entryValue.getRemarks() != null) {
                reportEntry.setRemarks(entryValue.getRemarks());
            }
            if (entryValue.getReEntry() != null) {
                reportEntry.setReEntry(entryValue.getReEntry());
            }
            if (entryValue.getReCheckRemarks() != null) {
                reportEntry.setReCheckRemarks(entryValue.getReCheckRemarks());
            }
            if (entryValue.getTestDate() != null) {
                reportEntry.setTestDate(entryValue.getTestDate());
            }
            if (entryValue.getLowerRange() != null) {
                reportEntry.setLowerRange(entryValue.getLowerRange());
            }
            if (entryValue.getUpperRange() != null) {
                reportEntry.setUpperRange(entryValue.getUpperRange());
            }
            if (entryValue.getOperateSign() != null) {
                reportEntry.setOperateSign(entryValue.getOperateSign());
            }
            if (entryValue.getOperateValue() != null) {
                reportEntry.setOperateValue(entryValue.getOperateValue());
            }
            if (entryValue.getUnitName() != null) {
                reportEntry.setUnitName(entryValue.getUnitName());
            }
            if (entryValue.getTestMethod() != null) {
                reportEntry.setTestMethod(entryValue.getTestMethod());
            }
            if (entryValue.getLowerAlertRange() != null) {
                reportEntry.setLowerAlertRange(entryValue.getLowerAlertRange());
            }
            if (entryValue.getUpperAlertRange() != null) {
                reportEntry.setUpperAlertRange(entryValue.getUpperAlertRange());
            }
            if (entryValue.getMultipleRange() != null) {
                reportEntry.setMultipleRange(entryValue.getMultipleRange());
            }

            entries.set(entries.indexOf(reportEntry), reportEntry);

            List<ParameterFormulaComponents> components = parameterFormulaComponentsRepository.findFormulaComponentsByParentParameterAndActive(reportEntry.getParameter(), true);

            if (entryValue.getFormatValue() != null) {
                reportEntry.setFormatValue(entryValue.getFormatValue());
            } else {
                for (ParameterFormulaComponents component : components) {
                    List<Formulas> componentFormulaList = formulasRepository.findFormulasByTestAndNameStartingWith(reportEntry.getTopMostParent(), component.getAlias() + "=");
                    if (componentFormulaList.isEmpty()) {
                        continue;
                    }
                    Formulas componentFormula = componentFormulaList.getFirst();
                    String[] sides = componentFormula.getName().split("=");
                    if (sides.length != 2) continue;

                    String leftSide = sides[0].trim();
                    String rightSide = sides[1].trim();

                    // Determine which side is the result (single value or number)
                    boolean leftIsNumber = leftSide.matches("\\d+");
                    boolean rightIsNumber = rightSide.matches("\\d+");
                    boolean leftIsAlias = leftSide.matches("[A-Za-z]+");
                    boolean rightIsAlias = rightSide.matches("[A-Za-z]+");

                    // Only allow formulas with one result alias or one result number
                    if ((leftIsAlias && rightIsAlias) || (leftIsNumber && rightIsNumber)) continue;

                    // Parse both sides for aliases
                    Function<String, List<String>> extractAliases = expr -> {
                        List<String> aliases = new ArrayList<>();
                        StringBuilder aliasBuilder = new StringBuilder();
                        for (char c : expr.toCharArray()) {
                            if (Character.isLetter(c)) {
                                aliasBuilder.append(c);
                            } else if ("+-/*:()".indexOf(c) >= 0) {
                                if (!aliasBuilder.isEmpty()) {
                                    aliases.add(aliasBuilder.toString());
                                    aliasBuilder.setLength(0);
                                }
                            }
                        }
                        if (!aliasBuilder.isEmpty()) {
                            aliases.add(aliasBuilder.toString());
                        }
                        return aliases;
                    };

                    List<String> leftAliases = extractAliases.apply(leftSide);
                    List<String> rightAliases = extractAliases.apply(rightSide);

                    // Check for invalid cases like A+B=C+D
                    if (leftAliases.size() > 1 && rightAliases.size() > 1) {
                        throw new IllegalArgumentException("Invalid formula: both sides have multiple aliases");
                    }

                    // For sum-to-number case: A+B+C+D=100
                    if (rightIsNumber && leftAliases.size() > 1) {
                        double sum = 0;
                        for (String alias : leftAliases) {
                            ParameterFormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                            if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                            ReportParameterEntries entry = entries.stream().filter(x -> x.getParameter().getId().equals(comp.getParameter().getId())).findFirst().orElse(null);
                            if (entry == null || entry.getValue() == null)
                                throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                            sum += Double.parseDouble(entry.getValue());
                        }
                        double expected = Double.parseDouble(rightSide);
                        if (Double.compare(sum, expected) != 0) {
                            throw new IllegalArgumentException("Sum of values does not match expected value: " + expected);
                        }
                        continue;
                    }

                    // For normal formulas, evaluate the expression
                    String exprSide;
                    String resultAlias;
                    boolean resultIsNumber;
                    if (leftIsAlias && !rightAliases.isEmpty()) {
                        resultAlias = leftSide;
                        exprSide = rightSide;
                        resultIsNumber = false;
                    } else if (rightIsAlias && !leftAliases.isEmpty()) {
                        resultAlias = rightSide;
                        exprSide = leftSide;
                        resultIsNumber = false;
                    } else if (leftIsNumber && !rightAliases.isEmpty()) {
                        resultAlias = null;
                        exprSide = rightSide;
                        resultIsNumber = true;
                    } else if (rightIsNumber && !leftAliases.isEmpty()) {
                        resultAlias = null;
                        exprSide = leftSide;
                        resultIsNumber = true;
                    } else {
                        continue;
                    }

                    // Replace aliases with their values in the expression
                    Map<String, String> aliasValueMap = new HashMap<>();
                    List<String> exprAliases = extractAliases.apply(exprSide);
                    for (String alias : exprAliases) {
                        ParameterFormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                        if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                        ReportParameterEntries entry = entries.stream().filter(x -> x.getParameter().getId().equals(comp.getParameter().getId())).findFirst().orElse(null);
                        if (entry == null || entry.getValue() == null)
                            throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                        aliasValueMap.put(alias, entry.getValue());
                    }
                    String exprToEval = exprSide;
                    for (Map.Entry<String, String> e : aliasValueMap.entrySet()) {
                        String value = e.getValue();
                        if (value != null && value.matches("^-?\\d+(\\.\\d+)?$")) {
                            // If value is an integer, append .0 to make it a double
                            if (!value.contains(".")) {
                                value = value + ".0";
                            }
                        }
                        exprToEval = exprToEval.replaceAll("\\b" + e.getKey() + "\\b", value);
                    }

                    // Evaluate the expression (simple math parser)
                    double result;
                    try {
                        result = new org.springframework.expression.spel.standard.SpelExpressionParser()
                                .parseExpression(exprToEval)
                                .getValue(Double.class);
                    } catch (NullPointerException ex) {
                        throw new IllegalArgumentException("Error evaluating formula: " + exprToEval, ex);
                    }

                    if (resultIsNumber) {
                        double expected = Double.parseDouble(resultAlias == null ? (leftIsNumber ? leftSide : rightSide) : resultAlias);
                        if (Double.compare(result, expected) != 0) {
                            throw new IllegalArgumentException("Formula result does not match expected value: " + expected);
                        }
                    } else {
                        ParameterFormulaComponents resultComponent = components.stream().filter(x -> Objects.equals(x.getAlias(), resultAlias)).findFirst().orElse(null);
                        if (resultComponent == null) continue;
                        ReportParameterEntries entryA = entries.stream().filter(x -> x.getParameter().getId().equals(resultComponent.getParameter().getId())).findFirst().orElse(null);
                        String valueStr = String.valueOf(result);
                        if (entryA.getFormatBasedReport()) {
                            entryA.setFormatValue(valueStr);
                        } else {
                            entryA.setValue(valueStr);
                        }
                        entries.set(entries.indexOf(entryA), entryA);
                    }
                }
            }
        });
        return ResponseEntity.ok(finalResult);
    }

    @PostMapping("/entry/parameter")
    @Tag(name = "Create Parameter Report Entry", description = "Create a new parameter report entry")
    ResponseEntity<?> setParameterReportEntries(Authentication authentication, @RequestBody SetEntryValueCollectionRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        request.getEntryValues().forEach(entryValue -> {
            ReportParameterEntries reportEntry = reportParameterEntriesRepository.findById(entryValue.getReportEntryId()).orElseThrow();
            if (entryValue.getValue() != null) {
                reportEntry.setEnteredBy(user);
                if (reportEntry.getFormatBasedReport()) {
                    reportEntry.setFormatValue(entryValue.getValue());
                } else {
                    reportEntry.setValue(entryValue.getValue());
                }
            }
            reportParameterEntriesRepository.save(reportEntry);
        });
        request.getEntryValues().forEach(entryValue -> {
            ReportParameterEntries reportEntry = reportParameterEntriesRepository.findById(entryValue.getReportEntryId()).orElseThrow();
            if (entryValue.getValue() != null) {
                reportEntry.setEnteredBy(user);
                if (reportEntry.getFormatBasedReport()) {
                    reportEntry.setFormatValue(entryValue.getValue());
                } else {
                    reportEntry.setValue(entryValue.getValue());
                }
            }
            if (entryValue.getImpression() != null) {
                reportEntry.setImpression(entryValue.getImpression());
            }
            if (entryValue.getHide() != null) {
                reportEntry.setHide(entryValue.getHide());
            }
            if (entryValue.getRemarks() != null) {
                reportEntry.setRemarks(entryValue.getRemarks());
            }
            if (entryValue.getReEntry() != null) {
                reportEntry.setReEntry(entryValue.getReEntry());
            }
            if (entryValue.getReCheckRemarks() != null) {
                reportEntry.setReCheckRemarks(entryValue.getReCheckRemarks());
            }
            if (entryValue.getTestDate() != null) {
                reportEntry.setTestDate(entryValue.getTestDate());
            }
            if (entryValue.getLowerRange() != null) {
                reportEntry.setLowerRange(entryValue.getLowerRange());
            }
            if (entryValue.getUpperRange() != null) {
                reportEntry.setUpperRange(entryValue.getUpperRange());
            }
            if (entryValue.getOperateSign() != null) {
                reportEntry.setOperateSign(entryValue.getOperateSign());
            }
            if (entryValue.getOperateValue() != null) {
                reportEntry.setOperateValue(entryValue.getOperateValue());
            }
            if (entryValue.getUnitName() != null) {
                reportEntry.setUnitName(entryValue.getUnitName());
            }
            if (entryValue.getTestMethod() != null) {
                reportEntry.setTestMethod(entryValue.getTestMethod());
            }
            if (entryValue.getLowerAlertRange() != null) {
                reportEntry.setLowerAlertRange(entryValue.getLowerAlertRange());
            }
            if (entryValue.getUpperAlertRange() != null) {
                reportEntry.setUpperAlertRange(entryValue.getUpperAlertRange());
            }
            if (entryValue.getMultipleRange() != null) {
                reportEntry.setMultipleRange(entryValue.getMultipleRange());
            }

            reportParameterEntriesRepository.save(reportEntry);

            List<ParameterFormulaComponents> components = parameterFormulaComponentsRepository.findFormulaComponentsByParentParameterAndActive(reportEntry.getParameter(), true);

            if (entryValue.getFormatValue() != null) {
                reportEntry.setFormatValue(entryValue.getFormatValue());
            } else {
                for (ParameterFormulaComponents component : components) {
                    List<ParameterFormulas> componentFormulaList = parametersFormulasRepository.findFormulasByParametersAndNameStartingWith(reportEntry.getParameter(), component.getAlias() + "=");
                    if (componentFormulaList.isEmpty()) {
                        continue;
                    }
                    ParameterFormulas componentFormula = componentFormulaList.getFirst();
                    String[] sides = componentFormula.getName().split("=");
                    if (sides.length != 2) continue;

                    String leftSide = sides[0].trim();
                    String rightSide = sides[1].trim();

                    // Determine which side is the result (single value or number)
                    boolean leftIsNumber = leftSide.matches("\\d+");
                    boolean rightIsNumber = rightSide.matches("\\d+");
                    boolean leftIsAlias = leftSide.matches("[A-Za-z]+");
                    boolean rightIsAlias = rightSide.matches("[A-Za-z]+");

                    // Only allow formulas with one result alias or one result number
                    if ((leftIsAlias && rightIsAlias) || (leftIsNumber && rightIsNumber)) continue;

                    // Parse both sides for aliases
                    Function<String, List<String>> extractAliases = expr -> {
                        List<String> aliases = new ArrayList<>();
                        StringBuilder aliasBuilder = new StringBuilder();
                        for (char c : expr.toCharArray()) {
                            if (Character.isLetter(c)) {
                                aliasBuilder.append(c);
                            } else if ("+-/*:()".indexOf(c) >= 0) {
                                if (!aliasBuilder.isEmpty()) {
                                    aliases.add(aliasBuilder.toString());
                                    aliasBuilder.setLength(0);
                                }
                            }
                        }
                        if (!aliasBuilder.isEmpty()) {
                            aliases.add(aliasBuilder.toString());
                        }
                        return aliases;
                    };

                    List<String> leftAliases = extractAliases.apply(leftSide);
                    List<String> rightAliases = extractAliases.apply(rightSide);

                    // Check for invalid cases like A+B=C+D
                    if (leftAliases.size() > 1 && rightAliases.size() > 1) {
                        throw new IllegalArgumentException("Invalid formula: both sides have multiple aliases");
                    }

                    // For sum-to-number case: A+B+C+D=100
                    if (rightIsNumber && leftAliases.size() > 1) {
                        double sum = 0;
                        for (String alias : leftAliases) {
                            ParameterFormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                            if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                            ReportParameterEntries entry = reportParameterEntriesRepository.findReportParameterEntriesByRecordAndParameter(reportEntry.getRecord(), comp.getParameter()).getFirst();
                            Optional<SetEntryValueRequest> setEntryValueRequest = request.getEntryValues().stream().filter(x -> Objects.equals(x.getReportEntryId(), entry.getId())).findFirst();
                            if (entry == null || entry.getValue() == null)
                                throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                            sum += Double.parseDouble(entry.getValue());
                        }
                        double expected = Double.parseDouble(rightSide);
                        if (Double.compare(sum, expected) != 0) {
                            throw new IllegalArgumentException("Sum of values does not match expected value: " + expected);
                        }
                        continue;
                    }

                    // For normal formulas, evaluate the expression
                    String exprSide;
                    String resultAlias;
                    boolean resultIsNumber;
                    if (leftIsAlias && !rightAliases.isEmpty()) {
                        resultAlias = leftSide;
                        exprSide = rightSide;
                        resultIsNumber = false;
                    } else if (rightIsAlias && !leftAliases.isEmpty()) {
                        resultAlias = rightSide;
                        exprSide = leftSide;
                        resultIsNumber = false;
                    } else if (leftIsNumber && !rightAliases.isEmpty()) {
                        resultAlias = null;
                        exprSide = rightSide;
                        resultIsNumber = true;
                    } else if (rightIsNumber && !leftAliases.isEmpty()) {
                        resultAlias = null;
                        exprSide = leftSide;
                        resultIsNumber = true;
                    } else {
                        continue;
                    }

                    // Replace aliases with their values in the expression
                    Map<String, String> aliasValueMap = new HashMap<>();
                    List<String> exprAliases = extractAliases.apply(exprSide);
                    for (String alias : exprAliases) {
                        ParameterFormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                        if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                        ReportParameterEntries entry = reportParameterEntriesRepository.findReportParameterEntriesByRecordAndParameter(reportEntry.getRecord(), comp.getParameter()).getFirst();
                        if (entry == null || entry.getValue() == null)
                            throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                        aliasValueMap.put(alias, entry.getValue());
                    }
                    String exprToEval = exprSide;
                    for (Map.Entry<String, String> e : aliasValueMap.entrySet()) {
                        String value = e.getValue();
                        if (value != null && value.matches("^-?\\d+(\\.\\d+)?$")) {
                            // If value is an integer, append .0 to make it a double
                            if (!value.contains(".")) {
                                value = value + ".0";
                            }
                        }
                        exprToEval = exprToEval.replaceAll("\\b" + e.getKey() + "\\b", value);
                    }

                    // Evaluate the expression (simple math parser)
                    double result;
                    try {
                        result = new org.springframework.expression.spel.standard.SpelExpressionParser()
                                .parseExpression(exprToEval)
                                .getValue(Double.class);
                    } catch (NullPointerException ex) {
                        throw new IllegalArgumentException("Error evaluating formula: " + exprToEval, ex);
                    }

                    if (resultIsNumber) {
                        double expected = Double.parseDouble(resultAlias == null ? (leftIsNumber ? leftSide : rightSide) : resultAlias);
                        if (Double.compare(result, expected) != 0) {
                            throw new IllegalArgumentException("Formula result does not match expected value: " + expected);
                        }
                    } else {
                        ParameterFormulaComponents resultComponent = components.stream().filter(x -> Objects.equals(x.getAlias(), resultAlias)).findFirst().orElse(null);
                        if (resultComponent == null) continue;
                        ReportParameterEntries entryA = reportParameterEntriesRepository.findReportParameterEntriesByRecordAndParameter(reportEntry.getRecord(), resultComponent.getParameter()).getFirst();
                        String valueStr = String.valueOf(result);
                        if (entryA.getFormatBasedReport()) {
                            entryA.setFormatValue(valueStr);
                        } else {
                            entryA.setValue(valueStr);
                        }
                        entryA.setEnteredBy(user);
                        reportParameterEntriesRepository.save(entryA);
                    }
                }
            }
        });
        return ResponseEntity.ok("Set all entries");
    }

    @PostMapping("/entry/report-entry-done")
    ResponseEntity<?> setReportEntryDone(@RequestBody EntryDoneRequest request) {
        List<BookingRecordTests> ids = new ArrayList<>();
        for (Integer id : request.getServiceIds()) {
            BookingRecordTests recordTests = bookingRecordTestsRepository.findById(id).orElseThrow();
            recordTests.setEntryDone(true);
            recordTests.setEntryDoneAt(Timestamp.from(Instant.now()));
            ids.add(recordTests);
        }
        bookingRecordTestsRepository.saveAll(ids);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/entry/{testBookingId}")
    @Tag(name = "Get Report Entries by Record ID", description = "Get all report entries by a record ID")
    ResponseEntity<?> getReportEntriesByRecordId(@PathVariable Integer testBookingId, @RequestParam(required = false) String deptName, @RequestParam(required = false) String testName, @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType) {
        TestBookings record = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<ReportEntries> reportEntries = reportEntryRepository.findReportEntriesByRecordAndTest_ServiceTypeAndTestNotInCancelledTests(record, serviceType);
        List<ReportParameterEntries> parameterEntries = reportParameterEntriesRepository.findByRecordAndParentTest_ServiceType(record, serviceType);
        List<SingleParameterReportEntryDTO> parameterReportEntryDTOS = parameterEntries.stream()
                .filter(x -> deptName == null || Objects.equals(x.getParentTest().getDepartment().getName(), deptName))
                .filter(x -> testName == null || (Objects.equals(x.getTopMostParent().getServiceName(), testName)))
                .filter(x -> x.getTopMostParent().getServiceType().equals(serviceType))
                .map(SingleParameterReportEntryDTO::fromReportEntry).toList();

        List<SingleReportEntryDTO> entryDTOS = reportEntries.stream()
//                .filter(x -> x.getHide() != null && !x.getHide())
                .filter(x -> {
                            List<TestChildren> testChildren = testChildrenRepository.findTestChildrenByParent(x.getTest());
                            boolean hasChildren = testChildren != null && !testChildren.isEmpty();
                            return deptName == null ||
                                    (Objects.equals(x.getTest().getDepartment().getName(), deptName))
                                            && (!Objects.equals(x.getTest().getServiceName(), x.getTopMostParent().getServiceName()) || !hasChildren);
                        }
                )
                .filter(x -> {
                    List<TestChildren> testChildren = testChildrenRepository.findTestChildrenByParent(x.getTest()).stream().filter(TestChildren::getActive).toList();
                    boolean hasChildren = !testChildren.isEmpty();
                    if (testName == null) {
                        return true;
                    }
                    if (Objects.equals(x.getTopMostParent().getServiceName(), testName)) {
                        if (!Objects.equals(x.getTest().getServiceName(), x.getTopMostParent().getServiceName())) {
                            return true;
                        } else {
                            return !hasChildren;
                        }
                    } else {
                        return false;
                    }
                })
                .map(SingleReportEntryDTO::fromReportEntry).toList();
        List<BookingRecordTests> bookingRecordTests = bookingRecordTestsRepository.findByRecord(record).stream().filter(x -> x.getTest().getServiceType().equals(serviceType)).toList();
        return ResponseEntity.ok(RecordEntryInfoDTO.builder()
                .associate(AssociateInfoDTO.fromAssociate(record.getAssociate()))
                .patient(PatientInfoDTO.fromPatient(record.getPatient()))
                .entries(entryDTOS)
                .parameterEntries(parameterReportEntryDTOS)
                .bookingRecordTests(bookingRecordTests.stream().map(BookingRecordTestInfoDTO::fromRecordTest).toList())
                .build());
    }

    @GetMapping("/entry/{testBookingId}/tree")
    @Tag(name = "Get Report Entries by Record ID")
    ResponseEntity<?> getReportEntriesTreeByRecordId(@PathVariable Integer testBookingId, @RequestParam(required = false) String deptName, @RequestParam(required = false) String testName, @RequestParam(required = false) Boolean reportEntryDone, @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType) {
        List<Integer> tests = bookingRecordTestsRepository.findByRecord(testBookingsRepository.findById(testBookingId).orElseThrow()).stream().filter(x -> reportEntryDone == null || x.getEntryDone() == reportEntryDone).map(x -> x.getTest().getId()).toList();
        ReportEntryTree tree = createReportEntryTree(testBookingId, deptName, testName, false, serviceType);
        List<TestTreeNodeWithEntryDTO> testTrees = tree.getTestTrees().stream()
                .filter(x -> tests.isEmpty() || tests.contains(x.getTestId()))
                .toList();
        tree.setTestTrees(testTrees);
        return ResponseEntity.status(HttpStatus.OK).body(tree);
    }

    @GetMapping("/remarks/{testBookingId}/")
    @Tag(name = "Get Report Remarks by Record ID", description = "Get all report remarks by a record ID")
    ResponseEntity<?> getReportRemarksByRecordId(@PathVariable Integer testBookingId, @RequestParam(required = false) String deptName, @RequestParam(required = false) String testName, @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<TestBookingRemarks> remarks = testBookingRemarksRepository.findByBooking(booking)
                .stream()
                .filter(x -> x.getTest().getServiceType().equals(serviceType))
                .filter(x -> deptName == null || Objects.equals(x.getTest().getDepartment().getName(), deptName))
                .filter(x -> testName == null || Objects.equals(x.getTest().getServiceName(), testName))
                .toList();
        return ResponseEntity.ok(remarks.stream().map(TestBookingRemarkDTO::fromTestBookingRemarks).toList());
    }

    @PostMapping("/remarks")
    @Tag(name = "Change Report Remarks by remark IDs")
    ResponseEntity<?> addReportRemarksByRecordId(@RequestBody List<SingleTestBookingRemarkCreationRequest> requests) {
        for (SingleTestBookingRemarkCreationRequest request : requests) {
            TestBookingRemarks remark = testBookingRemarksRepository.findById(request.getRemarkId()).orElseThrow();
            remark.setRemarks(request.getRemark());
            testBookingRemarksRepository.save(remark);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{testBookingId}/data/grouped")
    @Tag(name = "Get Report Data by Record ID", description = "Get all report data by a record ID")
    ResponseEntity<?> getReportDataGrouped(@PathVariable Integer testBookingId, @RequestParam(required = false) ServiceType serviceType) {
        TestBookings record = testBookingsRepository.findById(testBookingId).orElseThrow();

        List<BookingRecordTests> groupedRecordTests = bookingRecordTestsRepository.findByRecordAndApproved(record, true);

        List<ReportDataGroupResponse> groupedTests = switch (serviceType) {
            case PATHOLOGY ->
                    ReportDataGroupResponse.fromTestBookings(groupedRecordTests.stream().filter(x -> x.getTest().getServiceType() == ServiceType.PATHOLOGY).toList());
            case RADIOLOGY ->
                    ReportDataGroupResponse.fromTestBookings(groupedRecordTests.stream().filter(x -> x.getTest().getServiceType() == ServiceType.RADIOLOGY).toList());
            case null -> ReportDataGroupResponse.fromTestBookings(groupedRecordTests);
        };
        return ResponseEntity.ok(groupedTests);
    }

    @GetMapping("/{testBookingId}")
    ResponseEntity<?> getReportData(@PathVariable Integer testBookingId, @RequestParam(required = false) Timestamp timestamp, @RequestParam(required = false) Integer opdId, @RequestParam(required = false) Integer deptId, @RequestParam(required = false) Integer testId, @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType, @RequestParam(required = false, defaultValue = "false") Boolean draftMode) {
        TestBookings record = testBookingsRepository.findById(testBookingId).orElseThrow();
        ReportEntryTree tree = createReportEntryTree(testBookingId, null, null, null, serviceType);
        List<CancelledTestBookingTests> cancelledTests = cancelledTestBookingTestsRepository.findByTestBooking(record).stream()
                .filter(x -> x.getTest().getServiceType().equals(serviceType))
                .toList();
        List<TestBookingPayments> payments = testBookingPaymentsRepository.findByTestBooking(record).stream()
                .toList();
        List<TestBookingRemarkDTO> bookingRemarks = testBookingRemarksRepository.findByBooking(record).stream()
                .filter(x -> deptId == null || x.getTest().getDepartment().getId() == deptId)
                .map(TestBookingRemarkDTO::fromTestBookingRemarks)
                .toList();
        List<ReceptionTestInfoWithReportDetailsDTO> recordTests = (draftMode ? bookingRecordTestsRepository.findByRecordAndReceivedByLab(record, true) : bookingRecordTestsRepository.findByRecordAndApproved(record, true)).stream()
                .filter(x -> timestamp == null || x.getApprovedAt() != null && x.getApprovedAt() == timestamp)
                .filter(x -> opdId == null || x.getRecord().getId() == opdId)
                .filter(x -> deptId == null || x.getTest().getDepartment().getId() == deptId)
                .filter(x -> x.getTest().getServiceType().equals(serviceType))
                .filter(x -> draftMode || x.getApproved())
                .filter(x -> testId == null || Objects.equals(x.getTest().getId(), testId))
                .map(x -> {
                    List<TestSampleDetails> sampleDetails = testSampleDetailsRepository.findByTest(x.getTest());
                    List<PatientExplanatoryNotes> explanatoryNotes = patientExplanatoryNotesRepository.findAllByTest(x.getTest());
                    List<TestCharges> charges = testChargesRepository.findTestChargesByTests_IdAndAssociate(x.getTest().getId(), record.getAssociate());
                    TestCharges charge = charges.isEmpty() ? null : charges.getFirst();
                    String corporateCode = charge == null ? null : charge.getCorporateCode();
                    return ReceptionTestInfoWithReportDetailsDTO.fromTest(
                            x,
                            sampleDetails.stream().map(TestsSampleDetailDTO::fromTestSampleDetails).toList(),
                            explanatoryNotes,
                            tree.getTestTrees().stream()
                                    .filter(treeNode -> Objects.equals(treeNode.getTestId(), x.getTest().getId()))
                                    .findAny().orElse(null), cancelledTests, payments, bookingRemarks, corporateCode);
                }).toList();


        List<DoctorApprovals> doctorApprovals = doctorApprovalRepository.findByTestBooking(record);

        List<ReportDoctorApprovalResponse> approvalResponses = doctorApprovals.stream()
                .filter(x -> deptId == null || x.getDepartment().getId() == deptId)
                .map(x -> {
                    return ReportDoctorApprovalResponse.fromApprovalAndSignature(x, doctorAssignRepository.findByDoctor(x.getDoctor()));
                })
                .toList();


        return ResponseEntity.ok(ReportDataResponse.fromEntries(record, recordTests, approvalResponses, recordTests.getFirst().getCorporateCode()));
    }

    public ReportEntryTree createReportEntryTree(Integer testBookingId, String deptName, String testName, Boolean includeHidden, ServiceType serviceType) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<ReportEntries> reportEntries = reportEntryRepository
                .findReportEntriesByRecordAndTest_ServiceTypeAndTestNotInCancelledTests(booking, serviceType)
                .stream()
                .filter(x -> deptName == null || Objects.equals(x.getTest().getDepartment().getName(), deptName))
                .filter(x -> deptName == null || Objects.equals(x.getTest().getFormatBasedReport(), false))
                .filter(x -> testName == null || (Objects.equals(x.getTopMostParent().getServiceName(), testName)))
                .filter(x -> includeHidden == null || x.getHide() == includeHidden)
                // Add filter for active relationships
                .filter(x -> x.getParentChildLink() == null || x.getParentChildLink().getActive())
                .sorted(Comparator.comparing(x -> x.getParentChildLink() == null ? null : x.getParentChildLink().getSerialNumber(),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        List<ReportParameterEntries> parameterEntries = reportParameterEntriesRepository.findByRecordAndParentTest_ServiceType(booking, serviceType).stream()
                .filter(x -> deptName == null || Objects.equals(x.getParentTest().getDepartment().getName(), deptName))
                .filter(x -> deptName == null || Objects.equals(x.getParentTest().getFormatBasedReport(), false))
                .filter(x -> testName == null || (Objects.equals(x.getTopMostParent().getServiceName(), testName)))
                .filter(x -> includeHidden == null || x.getHide() == includeHidden)
                .sorted(Comparator.comparing(x -> x.getParameterChildLink() == null ? null : x.getParameterChildLink().getSerialNumber(), Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        List<TestTreeNodeWithEntryDTO> testsTrees = reportEntries.stream()
                .map(entry -> testTreeBuilder.buildTreeForSingleTestForReportEntry(booking, entry.getTopMostParent(), reportEntries, parameterEntries, entry.getTopMostParent(), true))
                .collect(Collectors.toMap(TestTreeNodeWithEntryDTO::getTestId, Function.identity(), (existing, replacement) -> existing))
                .values()
                .stream()
                .toList();

        return ReportEntryTree.builder()
                .testTrees(testsTrees.stream().filter(x -> deptName == null || Objects.equals(x.getDepartment().getName(), deptName)).toList())
                .associate(CompanyUserMinimalInfoDTO.builder().id(booking.getAssociate().getId()).name(booking.getAssociate().getName()).build())
                .patient(PatientInfoDTO.fromPatient(booking.getPatient()))
                .billId(booking.getBillId())
                .bookingId(booking.getBookingId())
                .build();
    }

    void setReportEntriesBasedOnFormulas(ReportEntries reportEntry, SetEntryValueRequest currentEntryValue, List<SetEntryValueRequest> entryValues, CompanyUsers user) {
        List<FormulaComponents> components = formulaComponentsRepository
                .findFormulaComponentsByParentTestAndTest_ActiveAndParentTest_ActiveTrue(
                        reportEntry.getParentChildLink().getParent(), true);

        // Filter out components where the test relationship is disabled
//        components = components.stream()
//                .filter(comp -> isTestRelationshipActive(comp.getParentTest(), comp.getTest()))
//                .toList();
        List<Formulas> allFormulas = formulasRepository.findFormulasByTest(reportEntry.getParentChildLink().getParent());
        if (currentEntryValue.getFormatValue() != null) {
            reportEntry.setFormatValue(currentEntryValue.getFormatValue());
        } else {
            for (FormulaComponents component : components) {
//                List<Formulas> componentFormulaList = formulasRepository.findFormulasByTestAndNameStartingWith(reportEntry.getParentChildLink().getParent(), component.getAlias() + "=");
                String componentAlias = component.getAlias();
                List<Formulas> componentFormulaList = allFormulas.stream()
                        .filter(f -> {
                            String[] sides = f.getName().split("=");
                            return sides.length == 2 && (sides[0].contains(componentAlias) || sides[1].contains(componentAlias));
                        }).toList();

                if (componentFormulaList.isEmpty()) {
                    continue;
                }
                Formulas componentFormula = componentFormulaList.getFirst();
                String[] sides = componentFormula.getName().split("=");
                if (sides.length != 2) continue;

                String leftSide = sides[0].trim();
                String rightSide = sides[1].trim();

                // Determine which side is the result (single value or number)
                boolean leftIsNumber = leftSide.matches("\\d+");
                boolean rightIsNumber = rightSide.matches("\\d+");
                boolean leftIsAlias = leftSide.matches("[A-Za-z]+");
                boolean rightIsAlias = rightSide.matches("[A-Za-z]+");

                // Only allow formulas with one result alias or one result number
                if ((leftIsAlias && rightIsAlias) || (leftIsNumber && rightIsNumber)) continue;

                // Parse both sides for aliases
                Function<String, List<String>> extractAliases = expr -> {
                    List<String> aliases = new ArrayList<>();
                    StringBuilder aliasBuilder = new StringBuilder();
                    for (char c : expr.toCharArray()) {
                        if (Character.isLetter(c)) {
                            aliasBuilder.append(c);
                        } else if ("+-/*:()".indexOf(c) >= 0) {
                            if (!aliasBuilder.isEmpty()) {
                                aliases.add(aliasBuilder.toString());
                                aliasBuilder.setLength(0);
                            }
                        }
                    }
                    if (!aliasBuilder.isEmpty()) {
                        aliases.add(aliasBuilder.toString());
                    }
                    return aliases;
                };

                List<String> leftAliases = extractAliases.apply(leftSide);
                List<String> rightAliases = extractAliases.apply(rightSide);

                // Check for invalid cases like A+B=C+D
                if (leftAliases.size() > 1 && rightAliases.size() > 1) {
                    throw new IllegalArgumentException("Invalid formula: both sides have multiple aliases");
                }

                // For sum-to-number case: A+B+C+D=100
                if (rightIsNumber && leftAliases.size() > 1) {
                    double sum = 0;
                    for (String alias : leftAliases) {
                        FormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                        if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                        ReportEntries entry = reportEntryRepository.findReportEntriesByRecordAndTestRange_TestAndTestNotInCancelledTests(reportEntry.getRecord(), comp.getTest()).getFirst();
                        Optional<SetEntryValueRequest> setEntryValueRequest = entryValues.stream().filter(x -> Objects.equals(x.getReportEntryId(), entry.getId())).findFirst();
                        if (entry == null || entry.getValue() == null)
                            throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                        sum += Double.parseDouble(entry.getValue());
                    }
                    double expected = Double.parseDouble(rightSide);
                    if (Double.compare(sum, expected) != 0) {
                        throw new IllegalArgumentException("Sum of values does not match expected value: " + expected);
                    }
                    continue;
                }

                // For normal formulas, evaluate the expression
                String exprSide;
                String resultAlias;
                boolean resultIsNumber;
                if (leftIsAlias && !rightAliases.isEmpty()) {
                    resultAlias = leftSide;
                    exprSide = rightSide;
                    resultIsNumber = false;
                } else if (rightIsAlias && !leftAliases.isEmpty()) {
                    resultAlias = rightSide;
                    exprSide = leftSide;
                    resultIsNumber = false;
                } else if (leftIsNumber && !rightAliases.isEmpty()) {
                    resultAlias = null;
                    exprSide = rightSide;
                    resultIsNumber = true;
                } else if (rightIsNumber && !leftAliases.isEmpty()) {
                    resultAlias = null;
                    exprSide = leftSide;
                    resultIsNumber = true;
                } else {
                    continue;
                }

                // Replace aliases with their values in the expression
                Map<String, String> aliasValueMap = new HashMap<>();
                List<String> exprAliases = extractAliases.apply(exprSide);
                for (String alias : exprAliases) {
                    FormulaComponents comp = components.stream().filter(x -> Objects.equals(x.getAlias(), alias)).findFirst().orElse(null);
                    if (comp == null) throw new IllegalArgumentException("Alias not found: " + alias);
                    ReportEntries entry = reportEntryRepository.findReportEntriesByRecordAndTestRange_TestAndTestNotInCancelledTests(reportEntry.getRecord(), comp.getTest()).getFirst();
                    if (entry == null){
                        throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                    }
                    if(entry.getValue() == null) {
                        Optional<SetEntryValueRequest> setEntryValueRequest = entryValues.stream().filter(x -> Objects.equals(x.getReportEntryId(), entry.getId())).findFirst();
                        if (setEntryValueRequest.isEmpty() || setEntryValueRequest.get().getValue() == null) {
                            throw new IllegalArgumentException("Entry value missing for alias: " + alias);
                        }
                        aliasValueMap.put(alias, setEntryValueRequest.get().getValue());
                    } else{
                        aliasValueMap.put(alias, entry.getValue());
                    }
                }
                String exprToEval = exprSide;
                for (Map.Entry<String, String> e : aliasValueMap.entrySet()) {
                    String value = e.getValue();
                    if (value != null && value.matches("^-?\\d+(\\.\\d+)?$")) {
                        // If value is an integer, append .0 to make it a double
                        if (!value.contains(".")) {
                            value = value + ".0";
                        }
                    }
                    exprToEval = exprToEval.replaceAll("\\b" + e.getKey() + "\\b", value);
                }

                // Evaluate the expression (simple math parser)
                double result;
                try {
                    if (exprToEval.contains(":")) {
                        // Handle ratio expressions like B:C
                        String[] ratioParts = exprToEval.split(":");
                        if (ratioParts.length == 2) {
                            double numerator = new org.springframework.expression.spel.standard.SpelExpressionParser()
                                    .parseExpression(ratioParts[0])
                                    .getValue(Double.class);
                            double denominator = new org.springframework.expression.spel.standard.SpelExpressionParser()
                                    .parseExpression(ratioParts[1])
                                    .getValue(Double.class);
                            double gcd = BigInteger.valueOf((long) numerator).gcd(BigInteger.valueOf((long) denominator)).doubleValue();
                            numerator /= gcd;
                            denominator /= gcd;
                            result = Double.NaN; // Not used for ratio, but set to avoid uninitialized warning
                            String ratioValue = ((int) numerator) + ":" + ((int) denominator);
                            if (resultIsNumber) {
                                throw new IllegalArgumentException("Cannot compare ratio to a single number");
                            } else {
                                FormulaComponents resultComponent = components.stream().filter(x -> Objects.equals(x.getAlias(), resultAlias)).findFirst().orElse(null);
                                if (resultComponent == null) continue;
                                ReportEntries entryA = reportEntryRepository.findReportEntriesByRecordAndTestRange_TestAndTestNotInCancelledTests(reportEntry.getRecord(), resultComponent.getTest()).getFirst();
                                if (entryA.getFormatBasedReport()) {
                                    entryA.setFormatValue(ratioValue);
                                } else {
                                    entryA.setValue(ratioValue);
                                }
                                entryA.setEnteredBy(user);
                                reportEntryRepository.save(entryA);
                            }
                            continue;
                        } else {
                            throw new IllegalArgumentException("Invalid ratio expression: " + exprToEval);
                        }
                    } else {
                        result = new org.springframework.expression.spel.standard.SpelExpressionParser()
                                .parseExpression(exprToEval)
                                .getValue(Double.class);
                    }
                } catch (NullPointerException ex) {
                    throw new IllegalArgumentException("Error evaluating formula: " + exprToEval, ex);
                }

                if (resultIsNumber) {
                    double expected = Double.parseDouble(resultAlias == null ? (leftIsNumber ? leftSide : rightSide) : resultAlias);
                    if (Double.compare(result, expected) != 0) {
                        throw new IllegalArgumentException("Formula result does not match expected value: " + expected);
                    }
                } else {
                    FormulaComponents resultComponent = components.stream().filter(x -> Objects.equals(x.getAlias(), resultAlias)).findFirst().orElse(null);
                    if (resultComponent == null) continue;
                    ReportEntries entryA = reportEntryRepository.findReportEntriesByRecordAndTestRange_TestAndTestNotInCancelledTests(reportEntry.getRecord(), resultComponent.getTest()).getFirst();
                    String valueStr = String.valueOf(result);
                    if (entryA.getFormatBasedReport()) {
                        entryA.setFormatValue(valueStr);
                    } else {
                        entryA.setValue(valueStr);
                    }
                    entryA.setEnteredBy(user);
                    reportEntryRepository.save(entryA);
                }
            }
        }
    }

//    @ExceptionHandler(IllegalArgumentException.class)
//    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
//        return ResponseEntity.badRequest().body(ErrorResponse.builder().error("ILLEGAL_ARGUMENT").description(ex.getMessage()).build().toString());
//    }
}
