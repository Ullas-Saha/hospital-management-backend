package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.TestChargeInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.TestCharges;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import com.derpstack.hospital_management_system_backend.models.requestmodels.TestChargeCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.AssociatesRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestChargesRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestsRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tests/charges")
@RequiredArgsConstructor
@Tag(name = "Test Charges management endpoints", description = "Endpoints used to create, get and delete tests charges")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TestChargesController {
    private final TestChargesRepository testChargesRepository;
    private final TestsRepository testsRepository;
    private final AssociatesRepository associatesRepository;

    @GetMapping("/{testId}")
    public ResponseEntity<?> getTestCharges(@PathVariable Integer testId) {
        List<TestChargeInfoDTO> charges = testChargesRepository.findTestChargesByTests_Id(testId).stream().map(TestChargeInfoDTO::fromTestCharges).toList();
        return ResponseEntity.ok(charges);
    }

    @PostMapping("/{testId}")
    public ResponseEntity<?> createTestCharges(@PathVariable Integer testId, @RequestBody TestChargeCreationRequest request) {
        Tests test = testsRepository.findById(testId).orElseThrow();
        Associates associate = associatesRepository.findById(request.getAssociateId()).orElseThrow();
        if (testChargesRepository.existsByAssociateAndTests(associate, test)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Test charges for this associate and test already exist.");
        }
        TestCharges testCharges = TestCharges.builder()
                .chargeType(request.getChargeType())
                .chargeBasedOn(request.getChargeBasedOn())
                .tests(test)
                .chargeAmount(request.getChargeAmount())
                .collectorChargeAmount(request.getCollectorChargeAmount())
                .gst(request.getGst())
                .newChargePct(request.getNewChargePct())
                .tax(request.getTax())
                .oldChargeAmount(request.getOldChargeAmount())
                .newChargeAmount(request.getNewChargeAmount())
                .collectorName(request.getCollectorName())
                .corporateCode(request.getCorporateCode())
                .displayName(request.getDisplayName())
                .effectiveFrom(request.getEffectiveFrom())
                .feesNotApplicable(request.getFeesNotApplicable())
                .associate(associate)
                .active(true)
                .build();

        testChargesRepository.save(testCharges);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{testChargeId}")
    public ResponseEntity<?> updateTestCharges(@PathVariable Integer testChargeId, @RequestBody TestChargeCreationRequest request) {
        TestCharges existingTestCharges = testChargesRepository.findById(testChargeId).orElseThrow();
        if (request.getAssociateId() != null) {
            Associates associate = associatesRepository.findById(request.getAssociateId()).orElseThrow();
            existingTestCharges.setAssociate(associate);
        }
        if (request.getChargeType() != null) existingTestCharges.setChargeType(request.getChargeType());
        if (request.getChargeBasedOn() != null) existingTestCharges.setChargeBasedOn(request.getChargeBasedOn());
        if (request.getChargeAmount() != null) existingTestCharges.setChargeAmount(request.getChargeAmount());
        if (request.getCollectorChargeAmount() != null) existingTestCharges.setCollectorChargeAmount(request.getCollectorChargeAmount());
        if (request.getGst() != null) existingTestCharges.setGst(request.getGst());
        if (request.getNewChargePct() != null) existingTestCharges.setNewChargePct(request.getNewChargePct());
        if (request.getTax() != null) existingTestCharges.setTax(request.getTax());
        if (request.getOldChargeAmount() != null) existingTestCharges.setOldChargeAmount(request.getOldChargeAmount());
        if (request.getNewChargeAmount() != null) existingTestCharges.setNewChargeAmount(request.getNewChargeAmount());
        if (request.getCollectorName() != null) existingTestCharges.setCollectorName(request.getCollectorName());
        if (request.getCorporateCode() != null) existingTestCharges.setCorporateCode(request.getCorporateCode());
        if (request.getDisplayName() != null) existingTestCharges.setDisplayName(request.getDisplayName());
        if (request.getEffectiveFrom() != null) existingTestCharges.setEffectiveFrom(request.getEffectiveFrom());
        if (request.getFeesNotApplicable() != null) existingTestCharges.setFeesNotApplicable(request.getFeesNotApplicable());
        if (request.getActive() != null) existingTestCharges.setActive(request.getActive()); // Assuming you want to keep it active after update
        testChargesRepository.save(existingTestCharges);
        return ResponseEntity.ok(existingTestCharges);
    }

    @PostMapping("/{testId}/enable")
    public ResponseEntity<?> enableTestCharges(@PathVariable Integer testId) {
        TestCharges testCharges = testChargesRepository.findById(testId).orElseThrow();
        testCharges.setActive(true);
        testChargesRepository.save(testCharges);
        return ResponseEntity.ok(testCharges);
    }

    @PostMapping("/{testId}/disable")
    public ResponseEntity<?> disableTestCharges(@PathVariable Integer testId) {
        TestCharges testCharges = testChargesRepository.findById(testId).orElseThrow();
        testCharges.setActive(false);
        testChargesRepository.save(testCharges);
        return ResponseEntity.ok(testCharges);
    }
}
