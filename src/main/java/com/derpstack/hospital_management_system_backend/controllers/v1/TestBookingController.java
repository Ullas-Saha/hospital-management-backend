package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.dto.TestCancellationReasonRequest;
import com.derpstack.hospital_management_system_backend.dto.testbooking.InstructionInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.testbooking.TestBookingBillInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import com.derpstack.hospital_management_system_backend.enums.ServiceType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ErrorResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.WorksheetDataResponse;
import com.derpstack.hospital_management_system_backend.models.responsemodels.WorksheetDataTestResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.BookingRecordTestsService;
import com.derpstack.hospital_management_system_backend.service.TestBookingsService;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import com.derpstack.hospital_management_system_backend.util.WorksheetDataConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(
        name = "Test Booking Endpoint",
        description = "Test Booking related endpoints mainly used to manage test bookings"
)
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TestBookingController {

    PatientsRepository patientsRepository;
    CompanyUserRepository companyUserRepository;
    AssociatesRepository associatesRepository;
    TestBookingsRepository testBookingsRepository;
    TestsRepository testsRepository;
    TestBookingTestsRepository testBookingTestsRepository;
    DoctorsRepository doctorsRepository;
    TypeOfDiscountRepository typeOfDiscountRepository;
    BookingRecordTestsRepository bookingRecordTestsRepository;
    TestBookingsService testBookingsService;
    BookingRecordTestsService bookingRecordTestsService;
    TestPatientInstructionsRepository testPatientInstructionsRepository;
    TestBookingPaymentsRepository testBookingPaymentsRepository;
    CancelledTestBookingTestsRepository cancelledTestBookingTestsRepository;
    DoctorApprovalRepository doctorApprovalRepository;
    DepartmentsRepository departmentsRepository;
    ReferralsRepository referralsRepository;
    PathologyController pathologyController;
    TestPackageRepository testPackageRepository;
    TestBookingPackagesRepository testBookingPackagesRepository;
    TestChargesRepository testChargesRepository;
    PhlebotomistsRepository phlebotomistsRepository;
    FormulaComponentsRepository formulaComponentsRepository;
    TestChildrenRepository testChildrenRepository;

    @PostMapping("/{patientId}")
    @Operation(description = "Create a test booking for a patient")
    ResponseEntity<?> createTestBooking(Authentication authentication, @RequestBody TestBookingWithTestCreationRequest request, @PathVariable Integer patientId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Associates associate = request.getTestBooking().getAssociateId() == null ? null : associatesRepository.findById(request.getTestBooking().getAssociateId()).orElse(null);
        Associates collector = request.getTestBooking().getCollectorId() == null ? null : associatesRepository.findById(request.getTestBooking().getCollectorId()).orElse(null);
        Phlebotomists phlebo = request.getTestBooking().getCollectorPhleboId() == null ? null : phlebotomistsRepository.findById(request.getTestBooking().getCollectorPhleboId()).orElse(null);
        Patients patients = patientsRepository.findById(patientId).orElseThrow();
        Doctors doctorPrimary = request.getTestBooking().getReferredByPrimary() == null ? null : doctorsRepository.findById(request.getTestBooking().getReferredByPrimary()).orElseThrow();
        Doctors doctorSecondary = request.getTestBooking().getReferredBySecondary() == null ? null : doctorsRepository.findById(request.getTestBooking().getReferredBySecondary()).orElseThrow();
        Doctors servicePerformedBy = request.getTestBooking().getServicePerformedBy() == null ? null : doctorsRepository.findById(request.getTestBooking().getServicePerformedBy()).orElseThrow();
        TypeOfDiscount discountType = request.getTestBooking().getDiscountTypeId() == null ? null : typeOfDiscountRepository.findById(request.getTestBooking().getDiscountTypeId()).orElseThrow();

        TestBookings booking = TestBookings.builder()
                .associate(associate)
                .company(user.getCompany())
                .bookedBy(user)
                .patient(patients)
                .orgProvidedService(request.getTestBooking().getOrgProvidedService())
                .referredFrom(request.getTestBooking().getReferredFrom())
                .referredByPrimary(doctorPrimary)
                .referredBySecondary(doctorSecondary)
                .collector(collector)
                .inHouseRemarks(request.getTestBooking().getInHouseRemarks())
                .remarks(request.getTestBooking().getRemarks())
                .bookedFor(request.getTestBooking().getBookedFor())
                .priority(request.getTestBooking().getPriority())
                .servicePerformedBy(servicePerformedBy == null ? null : servicePerformedBy.getCompanyUser())
                .informReportVerbally(request.getTestBooking().getInformReportVerbally())
                .houseCollection(request.getTestBooking().getHouseCollection())
                .outsideCollection(request.getTestBooking().getOutsideCollection())
                .reportDeliverAt(request.getTestBooking().getReportDeliverAt())
                .phlebotomistCharge(request.getTestBooking().getPhlebotomistCharge())
                .receivedAmount(request.getTestBooking().getReceivedAmount())
                .totalAmount(request.getTestBooking().getTotalAmount())
                .billTotal(request.getTestBooking().getBillTotal())
                .testDiscountAmount(request.getTestBooking().getTestDiscountAmount())
                .refundAmount(request.getTestBooking().getRefundAmount())
                .grossTotal(request.getTestBooking().getGrossTotal())
                .discountType(discountType)
                .netTotal(request.getTestBooking().getNetTotal())
                .collectorPhlebo(phlebo)
                .totalAmount(request.getTestBooking().getTotalAmount())
                .discount(request.getTestBooking().getDiscount())
                .dueAmount(request.getTestBooking().getDueAmount())
                .build();

        TestBookings savedBooking = testBookingsRepository.save(booking);

        TestBookings finalSavedBooking = savedBooking;
        List<TestBookingPayments> payments = request.getTestBooking().getPaymentMode().stream().map(x -> TestBookingPayments.builder()
                        .paymentType(PaymentType.PAYMENT)
                .collectedBy(user)
                .testBooking(finalSavedBooking)
                .paymentMode(x.getPaymentMode())
                .amount(x.getAmount()).build())
                .toList();
        List<TestBookingPayments> savedPayments = testBookingPaymentsRepository.saveAll(payments);
        double totalPayment = savedPayments.stream().mapToDouble(TestBookingPayments::getAmount).sum();
        if (totalPayment > savedBooking.getTotalAmount()) {
            double refundAmount = totalPayment - savedBooking.getTotalAmount();
            savedBooking.setRefundAmount(refundAmount);
            savedBooking.setReceivedAmount(totalPayment);
            savedBooking = testBookingsRepository.save(savedBooking);
        }


        List<BookingRecordTests> bookingRecordTests = new ArrayList<>();

        for (TestBookingTestCreationRequest bookingRequest : request.getTests()) {
            Tests test = testsRepository.findById(bookingRequest.getTestId()).orElseThrow();

            TestBookingTests testBookingTest = TestBookingTests.builder()
                    .test(test)
                    .rate(bookingRequest.getRate())
                    .discPercentage(bookingRequest.getDiscPercentage())
                    .discAmount(bookingRequest.getDiscAmount())
                    .payable(bookingRequest.getPayable())
                    .associateCharge(bookingRequest.getAssociateCharge())
                    .testBooking(savedBooking)
                    .build();

            testBookingTestsRepository.save(testBookingTest);

            bookingRecordTests.add(BookingRecordTests.builder()
                    .worksheetGenerated(false)
                    .entryDone(false)
                    .approved(false)
                    .verified(false)
                    .record(savedBooking)
                    .test(test)
                    .sampleCollected(false)
                    .receivedByLab(false)
                    .build());

        }

        List<TestPackage> packages = testPackageRepository.findByIdIn(request.getTestPackages().stream().map(TestBookingTestPackageCreationRequest::getPackageId).toList());

        for (TestPackage testPackage : packages) {
            if (!testPackage.getActive()) continue;
            TestPackageAssociateCharges charge = testPackage.getAssociateCharges().stream().filter(x -> Objects.equals(x.getAssociates().getId(), request.getTestBooking().getAssociateId())).findFirst().orElseThrow();
            TestBookingTestPackageCreationRequest currentReq = request.getTestPackages().stream().filter(x -> Objects.equals(x.getPackageId(), testPackage.getId())).findFirst().orElseThrow();
            TestBookingPackages testBookingPackage = TestBookingPackages.builder()
                    .testPackage(testPackage)
                    .testBooking(savedBooking)
                    .associateCharge(charge.getCharge())
                    .rate(currentReq.getPayable())
                    .payable(currentReq.getPayable())
                    .associateCharge(currentReq.getAssociateCharge())
                    .discAmount(currentReq.getDiscAmount())
                    .discPercentage(currentReq.getDiscPercentage())
                    .build();

            testBookingPackagesRepository.save(testBookingPackage);
            for (TestPackageTests mapping : testPackage.getTestMappings()) {
                if (!mapping.getActive()) continue;
                if (!mapping.getTest().getActive()) continue;

                TestBookingTests testBookingTest = TestBookingTests.builder()
                        .test(mapping.getTest())
                        .testBooking(savedBooking)
                        .testPackage(testPackage)
                        .build();

                testBookingTestsRepository.save(testBookingTest);

                bookingRecordTests.add(BookingRecordTests.builder()
                        .worksheetGenerated(false)
                        .entryDone(false)
                        .approved(false)
                        .verified(false)
                        .record(savedBooking)
                        .test(mapping.getTest())
                        .sampleCollected(false)
                        .receivedByLab(false)
                        .build());
            }

        }

        List<BookingRecordTests> radiologyTests = bookingRecordTestsRepository.saveAll(bookingRecordTests).stream().filter(x -> x.getTest().getServiceType().equals(ServiceType.RADIOLOGY)).toList();
        for (BookingRecordTests bookingRecordTest : radiologyTests) {
            bookingRecordTest.setSampleCollected(true);
            bookingRecordTest.setReceivedByLab(true);
        }

        List<BookingRecordTests> savedRadiologyTests = bookingRecordTestsRepository.saveAll(radiologyTests);
        for (BookingRecordTests bookingRecordTest : savedRadiologyTests) {
            pathologyController.processReceivedByLab(bookingRecordTest, user);
        }

        savedBooking.setBookingId(IdBuilderUtil.makeReportBookingId(savedBooking));
        savedBooking.setBillId(IdBuilderUtil.makeReportBillId(savedBooking.getId(), savedBooking.getCreatedAt()));

        return ResponseEntity.ok(TestBookingsDTO.fromTestBookings(testBookingsRepository.save(savedBooking), payments));
    }

    @PostMapping("/{bookingId}/tests")
    @Transactional(rollbackOn = Exception.class)
    @Operation(description = "Create a test booking for a patient")
    ResponseEntity<?> createTestUnderBooking(@RequestBody List<TestBookingTestCreationRequest> request, @PathVariable Integer bookingId) {
        for (TestBookingTestCreationRequest bookingRequest : request) {
            Tests test = testsRepository.findById(bookingRequest.getTestId()).orElseThrow();
            TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();

            TestBookingTests testBookingTest = TestBookingTests.builder()
                    .test(test)
                    .rate(bookingRequest.getRate())
                    .discPercentage(bookingRequest.getDiscPercentage())
                    .discAmount(bookingRequest.getDiscAmount())
                    .payable(bookingRequest.getPayable())
                    .associateCharge(bookingRequest.getAssociateCharge())
                    .testBooking(booking)
                    .build();

            testBookingTestsRepository.save(testBookingTest);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{bookingId}/tests")
    @Operation(description = "Get all test under a test booking")
    ResponseEntity<?> getTestBookingTests(@PathVariable Integer bookingId) {
        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
        return ResponseEntity.ok(testBookingTestsRepository.findTestBookingTestsByTestBooking(booking).stream().map(TestBookingTestDTO::fromTestBookingTests).toList());
    }

    @PostMapping("/cancel/{bookingId}/{testId}")
    @Operation(description = "Delete a test under a test booking")
    ResponseEntity<?> deleteTestUnderBooking(Authentication authentication, @PathVariable Integer bookingId, @PathVariable Integer testId, @RequestBody TestCancellationReasonRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestBookings booking = testBookingsRepository.findById(bookingId).
                orElseThrow();
        Tests test = testsRepository.findById(testId).orElseThrow();
        TestBookingTests bookedTest = testBookingTestsRepository.findByTestBookingAndTest(booking, test).orElseThrow();

        List<BookingRecordTests> recordTest = bookingRecordTestsRepository.findByRecord(booking);
        List<BookingRecordTests> filteredTests = recordTest.stream().filter(x -> Objects.equals(x.getTest().getId(), testId)).toList();

        if (!filteredTests.isEmpty() && filteredTests.getFirst().getEntryDone()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.builder().error("TEST_ALREADY_RECORDED").description("Test already has an entry value").build());
        }

        double testAmountAfterDiscount = bookedTest.getDiscPercentage() != 0 ?
                bookedTest.getRate() * bookedTest.getDiscPercentage() / 100 : bookedTest.getDiscAmount();
        double testPayable = bookedTest.getPayable() == null ? 0 : bookedTest.getPayable();
        double newBillTotal = booking.getBillTotal() - bookedTest.getRate();
        double newTestDiscountAmount = booking.getTestDiscountAmount() - testAmountAfterDiscount;
        double newGrossTotal = booking.getGrossTotal() - testPayable;
        double newNetTotal = booking.getNetTotal() - testPayable;
        double newTotalAmount = booking.getTotalAmount() - testPayable;

        double newRefundAmount = booking.getRefundAmount() == null ? 0 : booking.getRefundAmount();
        double existingDue = booking.getDueAmount() == null ? 0 : booking.getDueAmount();
        double newDueAmount = existingDue - testPayable;
        double newReceivedAmount = booking.getReceivedAmount();
        if (existingDue == 0) {
            newRefundAmount += testPayable;
//             newReceivedAmount -= testPayable;
            newDueAmount = 0;
        } else if (newReceivedAmount == 0) {
            newDueAmount = existingDue - testPayable;
        }

        if (newDueAmount < 0) {
            newRefundAmount += Math.abs(newDueAmount);
            newDueAmount = 0;
        }
//        else if(newDueAmount != 0 && newDueAmount < testPayable) {
//            newDueAmount = 0;
//            double refundVal = testPayable - existingDue;
//            newRefundAmount += refundVal;
//        }
//        else if (newDueAmount > 0 && newDueAmount < testPayable) {
//            double refundVal = testPayable - newDueAmount;
//            newReceivedAmount -= refundVal;
//            newDueAmount = 0;
//            newRefundAmount += refundVal;
//        }

        booking.setBillTotal(newBillTotal);
        booking.setTestDiscountAmount(newTestDiscountAmount);
        booking.setGrossTotal(newGrossTotal);
        booking.setNetTotal(newNetTotal);
        booking.setTotalAmount(newTotalAmount);
        booking.setDueAmount(newDueAmount);
        booking.setRefundAmount(newRefundAmount);
        booking.setRefundedAmount(newRefundAmount);
        booking.setReceivedAmount(newReceivedAmount);

        CancelledTestBookingTests cancelledTest = CancelledTestBookingTests.builder()
                .testBooking(booking)
                .test(bookedTest.getTest())
                .testCharge(bookedTest.getRate())
                .discount(bookedTest.getDiscAmount() == null ? bookedTest.getDiscPercentage() : bookedTest.getDiscAmount())
                .discountType(bookedTest.getDiscAmount() == null ? "Percentage" : "Amount")
                .reason(request.getReason())
                .cancelledBy(user)
                .build();

        CancelledTestBookingTests savedCancelledTest = cancelledTestBookingTestsRepository.save(cancelledTest);

        testBookingsRepository.save(booking);
        testBookingTestsRepository.delete(bookedTest);
        bookingRecordTestsRepository.deleteAll(bookingRecordTestsRepository.findByRecordAndTest_Id(booking, testId));
        return ResponseEntity.ok(CancelledTestBookingTestsDTO.fromEntity(savedCancelledTest));
    }

    @PostMapping("/refund/{bookingId}")
    @Operation(description = "Initiate refund for a cancelled test booking")
    ResponseEntity<?> initiateRefundForCancelledTestBooking(@RequestBody TestBookingPaymentCreationRequest request,Authentication authentication, @PathVariable Integer bookingId) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        TestBookings booking = testBookingsRepository.findById(bookingId).
                orElseThrow();

        Double refundAmount = request.getAmount() == null ? booking.getRefundAmount() : request.getAmount();

        TestBookingPayments refundPayment = TestBookingPayments.builder()
                .testBooking(booking)
                .paymentMode(request.getPaymentMode())
                .amount(refundAmount)
                .collectedBy(companyUser)
                .paymentType(PaymentType.REFUND)
                .build();
        testBookingPaymentsRepository.save(refundPayment);
        booking.setRefundedAmount(booking.getRefundAmount());
        booking.setRefunded(true);
        booking.setRefundedAt(Timestamp.from(Instant.now()));
        booking.setRefundedBy(companyUser);
        booking.setRefundAmount(booking.getRefundAmount() - refundAmount);
        testBookingsRepository.save(booking);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{bookingId}/{testId}")
    @Operation(description = "Add a test under a test booking")
    ResponseEntity<?> addTestUnderBooking(@PathVariable Integer bookingId, @PathVariable Integer testId, @RequestBody TestBookingTestCreationRequest request) {
        TestBookings booking = testBookingsRepository.findById(bookingId).
                orElseThrow();
        List<TestBookingTests> bookingTests = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking);
        Tests test = testsRepository.findById(testId).orElseThrow();

//        List<BookingRecordTests> bookingRecords = bookingRecordTestsRepository.findByRecord(booking);
//        for (BookingRecordTests bookingRecord : bookingRecords) {
//            if (bookingRecord.getReceivedByLab()) {
//                return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.builder().error("TEST_ALREADY_RECEIVED").description("Test already has been received by lab").build());
//            }
//        }
        if (bookingTests.stream().anyMatch(x -> Objects.equals(x.getTest().getId(), test.getId()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        TestBookingTests bookedTest = TestBookingTests.builder()
                .test(test)
                .rate(request.getRate())
                .discPercentage(request.getDiscPercentage())
                .discAmount(request.getDiscAmount())
                .payable(request.getPayable())
                .associateCharge(request.getAssociateCharge())
                .testBooking(booking)
                .build();

        double currentRefund = booking.getRefundAmount() == null ? 0 : booking.getRefundAmount();

        double testAmountAfterDiscount = request.getDiscPercentage() != 0.0 ?
                request.getRate() * request.getDiscPercentage() / 100 : request.getDiscAmount();

        double testPayable = request.getPayable() == null ? 0 : request.getPayable();
        double newBillTotal = booking.getBillTotal() + request.getRate();
        double newTestDiscountAmount = booking.getTestDiscountAmount() + testAmountAfterDiscount;
        double newGrossTotal = booking.getGrossTotal() + testPayable;
        double newNetTotal = booking.getNetTotal() + testPayable;
        double newTotalAmount = booking.getTotalAmount() + testPayable;
        double newDueAmount = booking.getDueAmount();
        double currentReceivedAmount = booking.getReceivedAmount() == null ? 0 : booking.getReceivedAmount();

        if (currentRefund >= testPayable) {
            currentRefund -= testPayable;
        } else {
            newDueAmount += testPayable - currentRefund;
            currentRefund = 0;
        }

        if (currentReceivedAmount == 0) {
            newDueAmount += testPayable;
        }

        booking.setBillTotal(newBillTotal);
        booking.setTestDiscountAmount(newTestDiscountAmount);
        booking.setGrossTotal(newGrossTotal);
        booking.setNetTotal(newNetTotal);
        booking.setTotalAmount(newTotalAmount);
        booking.setDueAmount(newDueAmount);
        booking.setRefundAmount(currentRefund);

        bookingRecordTestsRepository.save(
                BookingRecordTests.builder()
                        .record(booking)
                        .test(test)
                        .worksheetGenerated(false)
                        .entryDone(false)
                        .approved(false)
                        .verified(false)
                        .sampleCollected(false)
                        .receivedByLab(false)
                        .build()
        );
        testBookingTestsRepository.save(bookedTest);
        testBookingsRepository.save(booking);
        return ResponseEntity.ok(TestBookingTestDTO.fromTestBookingTests(bookedTest));
    }

    @PostMapping("/{bookingId}/packages")
    @Operation(description = "Add a test package under a test booking")
    ResponseEntity<?> addTestPackageUnderBooking(@PathVariable Integer bookingId, @RequestBody PackageAdditionToTestRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestBookings savedBooking = testBookingsRepository.findById(bookingId).orElseThrow();

        List<TestBookingPackages> existingPackages = testBookingPackagesRepository.findByTestBooking(savedBooking);

        for (TestBookingPackages testPackage: existingPackages) {
            List<TestBookingTests> tests = testBookingTestsRepository.findTestBookingTestsByTestBookingAndTestPackage(savedBooking, testPackage.getTestPackage());

        }

        List<TestPackage> packages = testPackageRepository.findByIdIn(request.getTestPackages().stream().map(TestBookingTestPackageCreationRequest::getPackageId).toList());


        List<BookingRecordTests> bookingRecordTests = new ArrayList<>();
        for (TestPackage testPackage : packages) {
            if (!testPackage.getActive()) continue;
            TestPackageAssociateCharges charge = testPackage.getAssociateCharges().stream().filter(x -> Objects.equals(x.getAssociates().getId(), request.getAssociateId())).findFirst().orElseThrow();
            TestBookingTestPackageCreationRequest currentReq = request.getTestPackages().stream().filter(x -> Objects.equals(x.getPackageId(), testPackage.getId())).findFirst().orElseThrow();
            TestBookingPackages testBookingPackage = TestBookingPackages.builder()
                    .testPackage(testPackage)
                    .testBooking(savedBooking)
                    .associateCharge(charge.getCharge())
                    .rate(currentReq.getPayable())
                    .payable(currentReq.getPayable())
                    .associateCharge(currentReq.getAssociateCharge())
                    .discAmount(currentReq.getDiscAmount())
                    .discPercentage(currentReq.getDiscPercentage())
                    .build();

            testBookingPackagesRepository.save(testBookingPackage);
            for (TestPackageTests mapping : testPackage.getTestMappings()) {
                if (!mapping.getActive()) continue;
                if (!mapping.getTest().getActive()) continue;

                TestBookingTests testBookingTest = TestBookingTests.builder()
                        .test(mapping.getTest())
                        .testBooking(savedBooking)
                        .testPackage(testPackage)
                        .build();

                testBookingTestsRepository.save(testBookingTest);

                bookingRecordTests.add(BookingRecordTests.builder()
                        .worksheetGenerated(false)
                        .entryDone(false)
                        .approved(false)
                        .verified(false)
                        .record(savedBooking)
                        .test(mapping.getTest())
                        .sampleCollected(false)
                        .receivedByLab(false)
                        .build());
            }

        }

        List<BookingRecordTests> radiologyTests = bookingRecordTestsRepository.saveAll(bookingRecordTests).stream().filter(x -> x.getTest().getServiceType().equals(ServiceType.RADIOLOGY)).toList();
        for (BookingRecordTests bookingRecordTest : radiologyTests) {
            bookingRecordTest.setSampleCollected(true);
            bookingRecordTest.setReceivedByLab(true);
        }

        List<BookingRecordTests> savedRadiologyTests = bookingRecordTestsRepository.saveAll(radiologyTests);
        for (BookingRecordTests bookingRecordTest : savedRadiologyTests) {
            pathologyController.processReceivedByLab(bookingRecordTest, user);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/patient-tests/{patientId}")
    ResponseEntity<?> getTestBookings(@PathVariable Integer patientId, Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Patients patients = patientsRepository.findById(patientId).orElseThrow();
        return ResponseEntity.ok(testBookingsRepository.findTestBookingsByPatientAndCompany(patients, user.getCompany(), PageRequest.of(offset, limit)).getContent().stream().map(x -> TestBookingsDTO.fromTestBookings(x, testBookingPaymentsRepository.findByTestBooking(x))).toList());
    }

//    @GetMapping("/")
//    ResponseEntity<?> getTestBookings(Authentication authentication, @RequestParam(defaultValue = "0") Integer offset, @RequestParam(defaultValue = "10") Integer limit) {
//        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
//        return ResponseEntity.ok(testBookingsRepository.findTestBookingsByCompany(user.getCompany(), PageRequest.of(offset, limit)).getContent().stream().map(TestBookingsDTO::fromTestBookings));
//    }

    @GetMapping("/{testBookingId}")
    ResponseEntity<?> getTestBooking(@PathVariable Integer testBookingId) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<TestBookingTests> reportEntries = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking);
        List<List<TestPatientInstructions>> allInstruction = reportEntries.stream()
                .map(x -> testPatientInstructionsRepository.findByTest(x.getTest()))
                .toList();

        Referrals referral = referralsRepository.findReferralsByAssociate(booking.getCollector()).isEmpty() ? null : referralsRepository.findReferralsByAssociate(booking.getCollector()).getFirst();
        List<AssociateTestChargeDTO> bookingTests = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking).stream().map((x) -> {

            Double payable = x.getPayable();

            if (payable == null) {
                return AssociateTestChargeDTO.builder().testId(x.getTest().getId()).testName(x.getTest().getServiceName()).charge(0d).build();
            }

            if (x.getDiscAmount() != null) {
                payable -= x.getDiscAmount();
            } else if (x.getDiscPercentage() != null) {
                payable -= payable * x.getDiscPercentage() / 100;
            }

            //TODO: Handle referral charges
//            if (referral != null && referral.getRefValue() != null) {
//                if (!Objects.equals(referral.getReferralType(), "PERCENTAGE")) {
//                    payable -= referral.getRefValue();
//                } else {
//                    payable -= payable * referral.getRefValue() / 100;
//                }
//            }

            return AssociateTestChargeDTO.builder().testId(x.getTest().getId()).testName(x.getTest().getServiceName()).charge(payable).build();
        }).toList();
        AssociateChargeDTO associateCharge = referral == null ? null : AssociateChargeDTO.builder()
//                .overAllCharge(associateTestChargeCalculatorService.calculateTestCharge(booking))
                .overAllCharge(bookingTests.stream().mapToDouble(AssociateTestChargeDTO::getCharge).sum())
                .testCharges(bookingTests)
                .build();
        List<InstructionInfoDTO> instructions = new ArrayList<>();
        for (List<TestPatientInstructions> instruction : allInstruction) {
            for (TestPatientInstructions testPatientInstructions : instruction) {
                if (testPatientInstructions.getInstruction() == null || testPatientInstructions.getInstruction().isEmpty()) {
                    continue;
                }
                instructions.add(InstructionInfoDTO.builder().serviceName(testPatientInstructions.getTest().getServiceName()).instruction(testPatientInstructions.getInstruction()).build());
            }
        }
        List<Tests> bookedTests = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking).stream()
                .map(TestBookingTests::getTest)
                .toList();

        String corporateCode = null;

        if (!bookedTests.isEmpty()) {
            Tests test = bookedTests.getFirst();
            List<TestCharges> charges = testChargesRepository.findTestChargesByTests_IdAndAssociate(test.getId(), booking.getAssociate());

            if (!charges.isEmpty()) {
                corporateCode = charges.getFirst().getCorporateCode();
            }
        }
        return ResponseEntity.ok(TestBookingBillInfoDTO.from(booking, reportEntries.stream().filter(x -> x.getTestPackage() == null).toList(), testBookingPackagesRepository.findByTestBooking(booking), instructions, testBookingPaymentsRepository.findByTestBooking(booking), associateCharge, cancelledTestBookingTestsRepository.findByTestBooking(booking), corporateCode));
    }

    @GetMapping("/records")
    @Tag(name = "Reception Record Retrieval", description = "Get all reception records under a company")
    ResponseEntity<?> getReceptionRecordsUnderACompany(Authentication authentication,
                                                       @RequestParam(required = false) Integer associateId,
                                                       @RequestParam(required = false) Double totalAmount,
                                                       @RequestParam(required = false) Double dueAmount,
                                                       @RequestParam(required = false) Double receivedAmount,
                                                       @RequestParam(required = false) List<Integer> recordId,
                                                       @RequestParam(required = false) Integer testId,
                                                       @RequestParam(required = false) Boolean sampleCollected,
                                                       @RequestParam(required = false) Boolean receivedByLab,
                                                       @RequestParam(required = false) Boolean entryDone,
                                                       @RequestParam(required = false) Boolean verified,
                                                       @RequestParam(required = false) Boolean approved,
                                                       @RequestParam(required = false) Integer departmentId,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
                                                       @RequestParam(required = false) Integer phleboId,
                                                       @RequestParam(required = false) Boolean worksheetGenerated,
                                                       @RequestParam(required = false) Integer opdId,
                                                       @RequestParam(required = false) String bookingId,
                                                       @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType,
                                                       @RequestParam(defaultValue = "10") Integer limit,
                                                       @RequestParam(defaultValue = "0") Integer offset) {

        if (recordId == null) {
            recordId = new ArrayList<>();
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<TestBookings> records = testBookingsService.getFilteredTests(
                recordId,
                bookingId,
                user.getCompany().getId(),
                associateId,
                totalAmount,
                dueAmount,
                receivedAmount,
                startDate != null ? Timestamp.from(startDate) : null,
                endDate != null ? Timestamp.from(endDate) : null,
                limit,
                offset
        );
//        List<ReceptionRecords> records = receptionRecordsRepository.findByCompany(user.getCompany());
        return ResponseEntity.ok(records.stream().map(record -> {
            List<BookingRecordTests> recordTests = bookingRecordTestsService.getFilteredTests(record, testId, sampleCollected, receivedByLab, entryDone, worksheetGenerated, verified, approved, departmentId).stream().filter(x -> x.getTest().getServiceType().equals(serviceType)).toList();
//            List<ReceptionRecordTests> recordTests = receptionRecordTestsRepository.findByRecord(record);
            return ReceptionRecordInfoDTO.fromRecordAndTests(record.getId(), record.getPriority(), record.getPatient(), recordTests, record.getTotalAmount(), record.getDueAmount(), record.getReceivedAmount(), record.getBookingId(), record.getBillId());
        }).filter(x -> !x.getTests().isEmpty()).toList());
    }

    @GetMapping("/records/no-filter")
    @Tag(name = "Reception Record Retrieval", description = "Get all reception records under a company")
    ResponseEntity<?> getReceptionRecordsUnderACompanyWithoutFilter(
            Authentication authentication,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "false") Boolean receivedByLab,
            @RequestParam(required = false, defaultValue = "false") Boolean sampleCollected,
            @RequestParam(required = false, defaultValue = "false") Boolean worksheetGenerated,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<TestBookings> records = testBookingsRepository.findTestBookingsByCompanyAndCreatedAtBetween(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate), PageRequest.of(offset, limit)).getContent();
        return ResponseEntity.ok(records.stream().map(record -> {
            List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecordAndSampleCollectedAndReceivedByLabAndWorksheetGenerated(record, sampleCollected, receivedByLab, worksheetGenerated);
            return ReceptionRecordInfoDTO.fromRecordAndTests(record.getId(), record.getPriority(), record.getPatient(), recordTests, record.getTotalAmount(), record.getDueAmount(), record.getReceivedAmount(), record.getBookingId(), record.getBillId());
        }).toList());
    }

    @DeleteMapping("/{bookingId}")
    ResponseEntity<?> deleteTestBooking(@PathVariable Integer bookingId) {
        testBookingsRepository.deleteById(bookingId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{bookingId}")
    ResponseEntity<?> updateTestBooking(@PathVariable Integer bookingId, @RequestBody TestBookingCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
        Associates associate = request.getAssociateId() == null ? null : associatesRepository.findById(request.getAssociateId()).orElse(null);
        Associates collector = request.getCollectorId() == null ? null : associatesRepository.findById(request.getCollectorId()).orElse(null);
        Doctors servicePerformedBy = request.getServicePerformedBy() == null ? null : doctorsRepository.findById(request.getServicePerformedBy()).orElse(null);
        Phlebotomists phlebo = request.getCollectorPhleboId() == null ? null : phlebotomistsRepository.findById(request.getCollectorPhleboId()).orElse(null);
        Doctors doctorPrimary = request.getReferredByPrimary() == null ? null : doctorsRepository.findById(request.getReferredByPrimary()).orElseThrow();
        Doctors doctorSecondary = request.getReferredBySecondary() == null ? null : doctorsRepository.findById(request.getReferredBySecondary()).orElseThrow();
        TypeOfDiscount discountType = request.getDiscountTypeId() == null ? null : typeOfDiscountRepository.findById(request.getDiscountTypeId()).orElse(null);

        if (collector != null) {
            booking.setCollector(collector);
            List<TestBookingTests> tests = testBookingTestsRepository.findTestBookingTestsByTestBooking(booking);

            for (TestBookingTests test : tests) {
                List<Referrals> allReferrals = referralsRepository.findReferralsByAssociate(collector);

                if (allReferrals.isEmpty()) {
                    continue;
                }

                Referrals referral = allReferrals.getFirst();

                //TODO: Handle referral charges
//                if (referral.getRefValue() != null) {
//                    if (!Objects.equals(referral.getReferralType(), "PERCENTAGE")) {
//                        test.setAssociateCharge(test.getPayable() - referral.getRefValue());
//                    } else {
//                        test.setAssociateCharge(test.getPayable() - (test.getPayable() * referral.getRefValue() / 100));
//                    }
//                }

                testBookingTestsRepository.save(test);
            }
        }

        if (associate != null) booking.setAssociate(associate);
        if (phlebo != null) booking.setCollectorPhlebo(phlebo);
        if (request.getReferredFrom() != null) booking.setReferredFrom(request.getReferredFrom());
        if (request.getReferredByPrimary() != null) booking.setReferredByPrimary(doctorPrimary);
        if (request.getReferredBySecondary() != null) booking.setReferredBySecondary(doctorSecondary);
        if (request.getInHouseRemarks() != null) booking.setInHouseRemarks(request.getInHouseRemarks());
        if (request.getRemarks() != null) booking.setRemarks(request.getRemarks());
        if (request.getPriority() != null) booking.setPriority(request.getPriority());
        if (request.getReportDeliverAt() != null) booking.setReportDeliverAt(request.getReportDeliverAt());
        if (request.getBookedFor() != null) booking.setBookedFor(request.getBookedFor());

        if (request.getOrgProvidedService() != null) booking.setOrgProvidedService(request.getOrgProvidedService());
        if (request.getInformReportVerbally() != null)
            booking.setInformReportVerbally(request.getInformReportVerbally());
        if (request.getHouseCollection() != null) booking.setHouseCollection(request.getHouseCollection());
        if (request.getOutsideCollection() != null) booking.setOutsideCollection(request.getOutsideCollection());
        if (request.getTotalAmount() != null) booking.setTotalAmount(request.getTotalAmount());
        if (request.getDiscount() != null) booking.setDiscount(request.getDiscount());
        if (request.getDueAmount() != null) booking.setDueAmount(request.getDueAmount());
        if (request.getReceivedAmount() != null) booking.setReceivedAmount(request.getReceivedAmount());
        if (request.getTotalAmount() != null) booking.setTotalAmount(booking.getTotalAmount());
        if (request.getServicePerformedBy() != null) booking.setServicePerformedBy(servicePerformedBy == null ? null : servicePerformedBy.getCompanyUser());
        if (request.getBillTotal() != null) booking.setBillTotal(request.getBillTotal());
        if (request.getTestDiscountAmount() != null) booking.setTestDiscountAmount(request.getTestDiscountAmount());
        if (request.getGrossTotal() != null) booking.setGrossTotal(request.getGrossTotal());
        booking.setDiscountType(discountType);
        if (request.getNetTotal() != null) booking.setNetTotal(request.getNetTotal());
        if (request.getRefundAmount() != null) booking.setRefundAmount(request.getRefundAmount());
        if (request.getPhlebotomistCharge() != null) booking.setPhlebotomistCharge(request.getPhlebotomistCharge());
        TestBookings updatedBooking = testBookingsRepository.save(booking);
//        List<TestBookingPayments> payments = testBookingPaymentsRepository.findByTestBooking(updatedBooking);
//        if (request.getPaymentMode() != null && !request.getPaymentMode().isEmpty()) {
//            payments = request.getPaymentMode().stream()
//                    .map(x -> TestBookingPayments.builder()
//                            .collectedBy(user)
//                            .testBooking(updatedBooking)
//                            .paymentMode(x.getPaymentMode())
//                            .amount(x.getAmount()).build())
//                            .toList();
//            testBookingPaymentsRepository.saveAll(payments);
//        }
        return ResponseEntity.ok(TestBookingsDTO.fromTestBookings(updatedBooking, new ArrayList<>()));
    }

    @PostMapping("/{bookingId}/payments")
    ResponseEntity<?> addTestBookingPayment(@PathVariable Integer bookingId, @RequestBody TestBookingPaymentCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();

        TestBookingPayments payment = TestBookingPayments.builder()
                .paymentType(PaymentType.PAYMENT)
                .collectedBy(user)
                .testBooking(booking)
                .paymentMode(request.getPaymentMode())
                .amount(request.getAmount())
                .build();

        Double receivedAmount = booking.getReceivedAmount() == null ? 0 : booking.getReceivedAmount();
        Double dueAmount = booking.getDueAmount() == null ? 0 : booking.getDueAmount();

        booking.setReceivedAmount(receivedAmount + request.getAmount());
        booking.setDueAmount(dueAmount - request.getAmount());

        testBookingsRepository.save(booking);

        TestBookingPayments savedPayment = testBookingPaymentsRepository.save(payment);
        return ResponseEntity.ok(TestBookingPaymentsDto.fromEntity(savedPayment));
    }

//    @PostMapping("/cancel/{bookingId}/{testBookingTestId}")
//    ResponseEntity<?> cancelTestBookingTest(@PathVariable Integer bookingId, @PathVariable Integer testBookingTestId, @RequestBody TestCancellationReasonRequest request) {
//        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
//        TestBookingTests testBookingTest = testBookingTestsRepository.findById(testBookingTestId).orElseThrow();
//        CancelledTestBookingTests cancelledTest = CancelledTestBookingTests.builder()
//                .testBooking(booking)
//                .test(testBookingTest.getTest())
//                .testCharge(testBookingTest.getRate())
//                .discount(testBookingTest.getDiscAmount() == null ? testBookingTest.getDiscPercentage() : testBookingTest.getDiscAmount())
//                .discountType(testBookingTest.getDiscAmount() == null ? "Percentage" : "Amount")
//                .reason(request.getReason())
//                .build();
//
//        CancelledTestBookingTests savedCancelledTest = cancelledTestBookingTestsRepository.save(cancelledTest);
//        testBookingTestsRepository.delete(testBookingTest);
//        return ResponseEntity.ok(CancelledTestBookingTestsDTO.fromEntity(savedCancelledTest));
//    }

//    @PostMapping("/add/{bookingId}")
//    ResponseEntity<?> addTestBookingTest(@PathVariable Integer bookingId, @RequestBody TestBookingTestCreationRequest request) {
//        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
//        Tests test = testsRepository.findById(request.getTestId()).orElseThrow();
//
//        TestBookingTests testBookingTest = TestBookingTests.builder()
//                .test(test)
//                .rate(request.getRate())
//                .discPercentage(request.getDiscPercentage())
//                .discAmount(request.getDiscAmount())
//                .payable(request.getPayable())
//                .associateCharge(request.getAssociateCharge())
//                .testBooking(booking)
//                .build();
//
//        testBookingTestsRepository.save(testBookingTest);
//        return ResponseEntity.ok(TestBookingTestDTO.fromTestBookingTests(testBookingTest));
//    }

    @GetMapping("/cancelled/{bookingId}")
    ResponseEntity<?> getCancelledTests(@PathVariable Integer bookingId, @RequestParam(required = false, defaultValue = "PATHOLOGY") ServiceType serviceType) {
        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
        return ResponseEntity.ok(cancelledTestBookingTestsRepository.findByTestBooking(booking).stream().filter(x -> x.getTest().getServiceType().equals(serviceType)).map(CancelledTestBookingTestsDTO::fromEntity).toList());
    }

    @PostMapping("/{bookingId}/verify")
    ResponseEntity<?> verifyTestBooking(@PathVariable Integer bookingId, @RequestParam List<Integer> verifiedTestIds, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        TestBookings booking = testBookingsRepository.findById(bookingId).orElseThrow();
        List<BookingRecordTests> recordTests = bookingRecordTestsRepository
                .findByRecord(booking)
                .stream().filter(recordTest -> verifiedTestIds.contains(recordTest.getId())).toList();
        for (BookingRecordTests testRecord : recordTests) {
            testRecord.setVerified(true);
            testRecord.setVerifiedBy(user);
            testRecord.setVerifiedAt(Timestamp.from(Instant.now()));
        }
        bookingRecordTestsRepository.saveAll(recordTests);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{testBookingId}/recall")
    ResponseEntity<?> backToEntry(@PathVariable Integer testBookingId, @RequestBody RecallTestRequest recallTestRequest) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<Integer> filterApprovals = recallTestRequest.getBookingRecordTestIds() == null ? new ArrayList<>() : recallTestRequest.getBookingRecordTestIds();
        List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecord(booking).stream().filter(x -> filterApprovals.contains(x.getId())).toList();
        for (BookingRecordTests testRecord : recordTests) {
            if (testRecord.getApproved()) {
                return ResponseEntity.badRequest().body(ErrorResponse.builder().error("TEST_ALREADY_APPROVED").description("Test already approved by doctor").build());
            }
        }
        for (BookingRecordTests testRecord : recordTests) {
            testRecord.setEntryDone(false);
            testRecord.setEntryDoneAt(null);
            testRecord.setVerified(false);
            testRecord.setVerifiedBy(null);
            testRecord.setVerifiedAt(null);
        }
        bookingRecordTestsRepository.saveAll(recordTests);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{testBookingId}/approve")
    ResponseEntity<?> approveTestBooking(@PathVariable Integer testBookingId, @RequestBody SingleDoctorTestApprovalRequest approval, @RequestParam(defaultValue = "false") Boolean blank) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        List<Integer> filterApprovals = approval.getBookingRecordTestIds() == null ? new ArrayList<>() : approval.getBookingRecordTestIds();
        List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecord(booking).stream().filter(x -> filterApprovals.contains(x.getId())).toList();

        for (BookingRecordTests testRecord : recordTests) {
            testRecord.setApproved(true);
            testRecord.setApprovedAt(Timestamp.from(Instant.now()));
        }
        bookingRecordTestsRepository.saveAll(recordTests);

        if (!blank && !recordTests.isEmpty()) {
            Doctors doctor = doctorsRepository.findById(approval.getDoctorId()).orElseThrow();
            Departments department = departmentsRepository.findById(approval.getDepartmentId()).orElseThrow();
            DoctorApprovals doctorApprovals = DoctorApprovals.builder().doctor(doctor).department(department).testBooking(booking).build();
            doctorApprovalRepository.save(doctorApprovals);
        }

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{testBookingId}/approvals/{doctorId}")
    ResponseEntity<?> deleteDoctorApproval(@PathVariable Integer testBookingId, @PathVariable Integer doctorId) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        Doctors doctor = doctorsRepository.findById(doctorId).orElseThrow();
        doctorApprovalRepository.deleteAll(doctorApprovalRepository.findByTestBookingAndDoctor(booking, doctor));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{testBookingId}/approvals")
    ResponseEntity<?> getApprovals(@PathVariable Integer testBookingId) {
        TestBookings booking = testBookingsRepository.findById(testBookingId).orElseThrow();
        return ResponseEntity.ok(doctorApprovalRepository.findByTestBooking(booking).stream().map(x ->
                DoctorApprovalInfo.builder().doctor(
                        CompanyUserMinimalInfoDTO.builder()
                                .id(x.getDoctor().getId())
                                .name(x.getDoctor().getCompanyUser().getName())
                                .build()
                ).department(
                        DepartmentMinimalInfoDTO.builder()
                                .id(x.getDepartment().getId())
                                .name(x.getDepartment().getName())
                                .build()
                ).build()
        ).toList());
    }

    @PostMapping("/worksheet")
    ResponseEntity<?> getWorksheetData(@RequestBody WorksheetDataRequest request) {
        List<WorksheetDataResponse> tests = new ArrayList<>();
        for (SingleWorksheetDataRequest data : request.getData()) {
            if (data.getBookingId() == null) {
                return ResponseEntity.badRequest().body(ErrorResponse.builder().error("INVALID_TEST_BOOKING_ID").description("Test booking ID is invalid").build());
            }

            if (data.getBookingRecordIds() == null || data.getBookingRecordIds().isEmpty()) continue;

            TestBookings booking = testBookingsRepository.findById(data.getBookingId()).orElseThrow();

            List<WorksheetDataTestResponse> worksheetTests = new ArrayList<>();
            List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecordAndIdIn(booking, data.getBookingRecordIds());
            for(BookingRecordTests recordTest : recordTests) {
                WorksheetDataTestResponse result = getWorksheetDataTestResponse(recordTest.getTest());
                if (result != null) worksheetTests.add(result);
            }

            tests.add(WorksheetDataResponse.of(booking.getBookingId(), worksheetTests));
        }

        return ResponseEntity.ok(tests);
    }

    @PostMapping("/worksheet/grouped")
    ResponseEntity<?> getWorksheetDataGrouped(@RequestBody WorksheetDataRequest request) {
        List<WorksheetDataResponse> tests = new ArrayList<>();
        for (SingleWorksheetDataRequest data : request.getData()) {
            if (data.getBookingId() == null) {
                return ResponseEntity.badRequest().body(ErrorResponse.builder().error("INVALID_TEST_BOOKING_ID").description("Test booking ID is invalid").build());
            }

            if (data.getBookingRecordIds() == null || data.getBookingRecordIds().isEmpty()) continue;

            TestBookings booking = testBookingsRepository.findById(data.getBookingId()).orElseThrow();

            List<WorksheetDataTestResponse> worksheetTests = new ArrayList<>();
            List<BookingRecordTests> recordTests = bookingRecordTestsRepository.findByRecordAndIdIn(booking, data.getBookingRecordIds());
            for(BookingRecordTests recordTest : recordTests) {
                WorksheetDataTestResponse result = getWorksheetDataTestResponse(recordTest.getTest());
                if (result != null) worksheetTests.add(result);
            }

            tests.add(WorksheetDataResponse.of(booking.getBookingId(), worksheetTests));
        }

        return ResponseEntity.ok(WorksheetDataConverter.convertToTestBookingDTOs(tests));
    }

    WorksheetDataTestResponse getWorksheetDataTestResponse(Tests test) {

        if (test == null) return null;

        List<Tests> childTests = testChildrenRepository.findTestChildrenByParentAndActiveTrue(test).stream().map(TestChildren::getChild).filter(Objects::nonNull).filter(x -> x.getActive() == null || x.getActive()).toList();
        List<WorksheetDataTestResponse> components = new ArrayList<>();

        for (Tests childTest: childTests) {
            components.add(getWorksheetDataTestResponse(childTest));
        }

        return WorksheetDataTestResponse.of(
                test.getId(),
                test.getServiceName(),
                components
        );
    }
}
