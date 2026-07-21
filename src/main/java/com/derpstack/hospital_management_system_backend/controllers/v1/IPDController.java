package com.derpstack.hospital_management_system_backend.controllers.v1;


import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.exceptions.ActiveAdmissionAlreadyExistsException;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.CompanyUserRepository;
import com.derpstack.hospital_management_system_backend.service.*;
import com.derpstack.hospital_management_system_backend.specifications.BedSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ipd")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDController {

    IPDPatientsService ipdPatientsService;
    FloorService floorService;
    WardService wardService;
    BedService bedService;

    IPDServiceCategoryService ipdServiceCategoryService;
    IPDServiceService ipdServiceService;
    IPDServiceChargeMappingWithAssociateService ipdServiceChargeByAssociate;

    CompanyUserRepository companyUserRepository;
    IPDAdmissionService ipdAdmissionService;
    IPDBedTrackingService ipdBedTrackingService;

    IPDDischargeService ipdDischargeService;
    IPDBillingService ipdbillingService;
    private final IPDPaymentsService iPDPaymentsService;

    @PostMapping("/patient/{patientId}")
    ResponseEntity<?> createIPDPatient(@PathVariable Integer patientId, @RequestBody IPDPatientCreationRequest request) {
        IPDPatients patient = ipdPatientsService.createIPDPatient(request, patientId);
        return ResponseEntity.ok().body(IPDPatientDTO.from(patient));
    }

    @GetMapping("/patient/{patientId}")
    ResponseEntity<?> getIPDPatient(@PathVariable Integer patientId) {
        IPDPatients patient = ipdPatientsService.getIPDPatient(patientId);
        return ResponseEntity.ok().body(IPDPatientDTO.from(patient));
    }

    @PutMapping("/patient/{patientId}")
    ResponseEntity<?> updateIPDPatient(@PathVariable Integer patientId, @RequestBody IPDPatientCreationRequest request) {
        IPDPatients patients = ipdPatientsService.updateIPDPatient(request, patientId);
        return ResponseEntity.ok().body(IPDPatientDTO.from(patients));
    }

    @GetMapping("/floor")
    ResponseEntity<?> getAllFloors(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        return ResponseEntity.ok().body(floorService.getAllFloors(user.getCompany()).stream().map(FloorDTO::from).toList());
    }

    @PostMapping("/floor")
    ResponseEntity<?> createFloor(@RequestBody FloorCreationRequest request, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Floor floor = floorService.createFloor(request, user.getCompany());
        return ResponseEntity.ok().body(FloorDTO.from(floor));

    }

    @PutMapping("/floor/{floorId}")
    ResponseEntity<?> updateFloor(@PathVariable Integer floorId, @RequestBody FloorCreationRequest request) {
        Floor floor = floorService.updateFloor(request, floorId);
        return ResponseEntity.ok().body(FloorDTO.from(floor));
    }

    @DeleteMapping("/floor/{floorId}")
    ResponseEntity<?> deleteFloor(@PathVariable Integer floorId) {
        floorService.deleteFloor(floorId);
        return ResponseEntity.ok().body("Floor Deleted successfully");
    }

    @GetMapping("/ward")
    ResponseEntity<?> getAllWards(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok().body(wardService.getAllWards(user.getCompany()).stream().map(WardDTO::from).toList());
    }

    @PostMapping("/ward/{floorId}")
    ResponseEntity<?> createWard(@PathVariable Integer floorId, @RequestBody WardCreationRequest request) {
        Ward ward = wardService.createWard(request, floorId);
        return ResponseEntity.ok().body(WardDTO.from(ward));

    }

    @PutMapping("/ward/{floorId}/{wardId}")
    ResponseEntity<?> updateWard(@PathVariable Integer floorId, @PathVariable Integer wardId, @RequestBody WardCreationRequest request) {
        Ward ward = wardService.updateWard(request, floorId, wardId);
        return ResponseEntity.ok().body(WardDTO.from(ward));
    }

    @DeleteMapping("/ward/{wardId}")
    ResponseEntity<?> deleteWard(@PathVariable Integer wardId) {
        wardService.deleteWard(wardId);
        return ResponseEntity.ok().body("Ward Deleted successfully");
    }

    @GetMapping("/bed")
    ResponseEntity<?> getAllBeds(Authentication authentication, @RequestParam(required = false) String bedNo, @RequestParam(required = false) Boolean active, @RequestParam(required = false) Boolean isOccupied, @RequestParam(required = false, defaultValue = "10") Integer limit, @RequestParam(required = false, defaultValue = "0") Integer offset) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Specification<Bed> specification = BedSpecification.filterByCriteria(bedNo, active, isOccupied, user.getCompany());
        return ResponseEntity.ok().body(bedService.getAllBeds(specification, limit, offset));
    }

    @PostMapping("/bed/{wardId}")
    ResponseEntity<?> createBed(@PathVariable Integer wardId, @RequestBody BedCreationRequest request) {
        Bed bed = bedService.createBed(request, wardId);
        return ResponseEntity.ok().body(BedDTO.from(bed));
    }

    @PutMapping("/bed/{wardId}/{bedId}")
    ResponseEntity<?> updateBed(@PathVariable Integer wardId, @PathVariable Integer bedId, @RequestBody BedCreationRequest request) {
        Bed bed = bedService.updateBed(request, wardId, bedId);
        return ResponseEntity.ok().body(BedDTO.from(bed));
    }

    @DeleteMapping("/bed/{bedId}")
    ResponseEntity<?> deleteBed(@PathVariable Integer bedId) {
        bedService.deleteBed(bedId);
        return ResponseEntity.ok().body("Bed Deleted successfully");
    }


    // Start IPD Service Category - CURD Operation
    @GetMapping("/service/category")
    ResponseEntity<?> getAllServiceCategory(Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok().body(ipdServiceCategoryService.getAllServiceCategory(user.getCompany()).stream().map(IPDServiceCategoryDTO::from).toList());
    }

    @PostMapping("/service/category")
    ResponseEntity<?> createCategory(Authentication authentication, @RequestBody IPDServiceCategoryCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        IPDServiceCategory ipdServiceCategory = ipdServiceCategoryService.createCategory(request, user.getCompany());
        return ResponseEntity.ok().body(IPDServiceCategoryDTO.from(ipdServiceCategory));
    }

    @PutMapping("/service/category/{categoryId}")
    ResponseEntity<?> updateCategory(@PathVariable Integer categoryId, @RequestBody IPDServiceCategoryCreationRequest request) {
        IPDServiceCategory ipdServiceCategory = ipdServiceCategoryService.updateCategory(request, categoryId);
        return ResponseEntity.ok().body(IPDServiceCategoryDTO.from(ipdServiceCategory));
    }

    @DeleteMapping("/service/category/{categoryId}")
    ResponseEntity<?> deleteCategory(@PathVariable Integer categoryId) {
        ipdServiceCategoryService.deleteCategory(categoryId);
        return ResponseEntity.ok().body("IPD Service Category Deleted.");
    }

    //  IPD Service - CURD Operation
    @GetMapping("/service")
    ResponseEntity<?> getAllIPDService(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            @RequestParam(required = false, defaultValue = "0") Integer offset
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Page<IPDService> servicePage = ipdServiceService.getAllIPDService(user.getCompany(), limit, offset);
        return ResponseEntity.ok().body(new PaginatedResponse<>(
                servicePage.getTotalPages(),
                servicePage.getTotalElements(),
                servicePage.getNumber(),
                servicePage.getSize(),
                servicePage.getContent().stream().map(x -> IPDServiceDTO.from(x, null, null)).toList()
        ));
    }

    @PostMapping("/service/{categoryId}")
    ResponseEntity<?> createIPDService(@RequestBody IPDServiceCreationRequest request, @PathVariable Integer categoryId) {
        IPDService ipdService = ipdServiceService.createIPDService(request, categoryId);
        return ResponseEntity.ok().body(IPDServiceDTO.from(ipdService, null, null));
    }

    @PutMapping("/service/{categoryId}/{serviceId}")
    ResponseEntity<?> updateIPDService(@RequestBody IPDServiceCreationRequest request, @PathVariable Integer categoryId, @PathVariable Integer serviceId) {
        IPDService ipdService = ipdServiceService.updateIPDService(request, categoryId, serviceId);
        return ResponseEntity.ok().body(IPDServiceDTO.from(ipdService, null, null));
    }

    // IPD Service Charge Mapping With Associate
    @GetMapping("/service/{serviceId}/charges")
    ResponseEntity<?> getIPDServiceCharges(Authentication authentication, @PathVariable Integer serviceId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok().body(ipdServiceChargeByAssociate.getIPDServiceCharges(user.getCompany(), serviceId)
                .stream().map(IPDServiceChargeMappingAssociateDTO::from).toList());
    }

    @PostMapping("/service/{serviceId}/{associateId}/charge")
    ResponseEntity<?> createIPDServiceCharge(@RequestBody IPDServiceChargeMappingWithAssociateCreationRequest request,
                                             @PathVariable Integer serviceId, @PathVariable Integer associateId) {
        IPDServiceChargeMappingWithAssociate ipdServiceChargeMappingWithAssociate =
                ipdServiceChargeByAssociate.createIPDServiceCharge(request, serviceId, associateId);
        return ResponseEntity.ok().body(IPDServiceChargeMappingAssociateDTO.from(ipdServiceChargeMappingWithAssociate));
    }

    @PutMapping("/service/{associateId}/charge/{chargeId}")
    ResponseEntity<?> updateIPDServiceCharge(@RequestBody IPDServiceChargeMappingWithAssociateCreationRequest request,
                                             @PathVariable Integer chargeId, @PathVariable Integer associateId) {
        IPDServiceChargeMappingWithAssociate updateCharge =
                ipdServiceChargeByAssociate.updateIPDServiceCharge(request, chargeId, associateId);
        return ResponseEntity.ok().body(IPDServiceChargeMappingAssociateDTO.from(updateCharge));
    }


    //    For IPD Admission - Booking
    @GetMapping("/admission/bookings")
    ResponseEntity<?> getAdmissions(
            Authentication authentication,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Timestamp startDate,
            @RequestParam(required = false) Timestamp endDate,
            @RequestParam(required = false) Boolean discharged,
            @RequestParam(required = false) String mixedSearch,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "10") Integer limit
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        return ResponseEntity.ok().body(
                ipdAdmissionService.getAllAdmission(mixedSearch, active, discharged, startDate, endDate, user.getCompany(), offset, limit)
        );
    }

    @PostMapping("/admission/{patientId}")
    ResponseEntity<?> registerAdmission(Authentication authentication, @PathVariable Integer patientId, @RequestBody IPDAdmissionCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        try {
            IPDAdmission ipdAdmission = ipdAdmissionService.registerAdmission(request, patientId, user.getCompany());
            return ResponseEntity.ok().body(IPDAdmissionDTO.from(ipdAdmission));
        } catch (ActiveAdmissionAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @GetMapping("/admission/{admissionId}")
    ResponseEntity<?> getAdmissionById(@PathVariable Integer admissionId) {
        return ResponseEntity.ok().body(ipdAdmissionService.getAdmissionById(admissionId));
    }

    @PutMapping("/admission/{admissionId}")
    ResponseEntity<?> updateAdmission(@RequestBody IPDAdmissionCreationRequest request, @PathVariable Integer admissionId) {
        IPDAdmission ipdAdmission = ipdAdmissionService.updateAdmission(request, admissionId);
        return ResponseEntity.ok().body(IPDAdmissionDTO.from(ipdAdmission));
    }

    @GetMapping("/admission/bed/records/{admissionId}")
    ResponseEntity<?> getBedTrackingRecords(@PathVariable Integer admissionId) {
        return ResponseEntity.ok().body(
                ipdBedTrackingService.getAllBedTrackingRecords(admissionId)
        );
    }

    @PostMapping("/admission/bed/assign/{admissionId}")
    ResponseEntity<?> assignBedToAdmission(@PathVariable Integer admissionId, @RequestBody BedBookingTrackingCreationRequest request) {
        return ResponseEntity.ok().body(ipdBedTrackingService.createBedTrackingRecord(admissionId, request.bedId(), request.reason()));
    }

    @GetMapping("/discharge/{admissionId}")
    ResponseEntity<IPDDischargeDTO> getById(@PathVariable Integer admissionId) {
        IPDDischarge discharge = ipdDischargeService.getById(admissionId);
        return ResponseEntity.ok().body(IPDDischargeDTO.from(discharge));
    }

    @PostMapping("/discharge/{admissionId}")
    ResponseEntity<?> createDischarge(Authentication authentication, @RequestBody IPDDischargeCreationRequest request, @PathVariable Integer admissionId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        IPDDischarge ipdDischarge = ipdDischargeService.createDischarge(request, user.getCompany(), admissionId);
        return ResponseEntity.ok().body(IPDDischargeDTO.from(ipdDischarge));
    }

    @PutMapping("/discharge/{admissionId}")
    ResponseEntity<?> updateDischarge(@RequestBody IPDDischargeCreationRequest request, @PathVariable Integer admissionId) {
        IPDDischarge ipdDischarge = ipdDischargeService.updateDischarge(request, admissionId);
        return ResponseEntity.ok().body(IPDDischargeDTO.from(ipdDischarge));
    }

    @GetMapping("bill/{admissionId}")
    ResponseEntity<?> getBill(@PathVariable Integer admissionId) {
        IPDBilling ipdBilling = ipdbillingService.findByAdmissionId(admissionId).orElseThrow();
        return ResponseEntity.ok().body(IPDBillingDTO.fromEntity(ipdBilling));
    }

    @GetMapping("/bill")
    ResponseEntity<?> getAllBills(
            Authentication authentication,
            @RequestParam(required = false) Timestamp startDate,
            @RequestParam(required = false) Timestamp endDate,
            @RequestParam(required = false) Integer admissionId,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "10") Integer limit
    ) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        PaginatedResponse<IPDBillingDTO> billingPage = ipdbillingService.findByCriteria(
                user.getCompany(), startDate, endDate, limit, offset, admissionId
        );
        return ResponseEntity.ok().body(billingPage);
    }

    @PostMapping("/bill/{admissionId}")
    ResponseEntity<?> createBill(Authentication authentication, @RequestBody IPDBillingCreationRequest request, @PathVariable Integer admissionId) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Optional<IPDBilling> billing = ipdbillingService.findByAdmissionId(admissionId);
        if (billing.isPresent()) {
            return ResponseEntity.ok().body(IPDBillingDTO.fromEntity(ipdbillingService.updateBill(request, admissionId)));
        }
        IPDBilling ipdBilling = ipdbillingService.createBill(request, admissionId, user.getCompany());
        return ResponseEntity.ok().body(IPDBillingDTO.fromEntity(ipdBilling));
    }

    @PutMapping("/bill/{billId}")
    ResponseEntity<?> updateBill(@RequestBody IPDBillingCreationRequest request, @PathVariable Integer billId) {
        IPDBilling ipdBilling = ipdbillingService.updateBill(request, billId);
        return ResponseEntity.ok().body(IPDBillingDTO.fromEntity(ipdBilling));
    }

    @PostMapping("/payments/{admissionId}")
    ResponseEntity<?> makePayment(Authentication authentication,@PathVariable Integer admissionId, @RequestBody IPDPaymentsCreationRequest request) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        return ResponseEntity.ok().body(iPDPaymentsService.addPaymentsToAdmission(admissionId,user.getCompany(), request));
    }

    @GetMapping("/payments/{admissionId}")
    ResponseEntity<?> getPaymentsByAdmissionId(@PathVariable Integer admissionId) {
        return ResponseEntity.ok().body(iPDPaymentsService.getCollectivePaymentsByAdmissionId(admissionId));
    }

}
