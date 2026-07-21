package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.AssociateWithReferralInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.AssociateCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.AssociateWithReferralCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.ReferralCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.ActiveInactiveResponse;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.ReferralManagementService;
import com.derpstack.hospital_management_system_backend.specifications.GlobalReferralsSpecification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/associates")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Associates Endpoints",
        description = "Associates related endpoints used to manage associates"
)
public class AssociateController {
    AssociatesRepository associatesRepository;
    CompanyUserRepository companyUserRepository;
    MarketExecRepository marketExecRepository;
    ReferralsRepository referralsRepository;
    GlobalReferralsRepository globalReferralsRepository;
    ReferralManagementService referralManagementService;

    @PostMapping("/{associateId}/enable")
    ResponseEntity<?> enableAssociateActiveStatus(Authentication authentication,@PathVariable("associateId") Integer associateId) {
        Associates associate = associatesRepository.findById(associateId).orElseThrow();
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (!associate.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        associate.setActive(true);
        associatesRepository.save(associate);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @PostMapping("/{associateId}/disable")
    ResponseEntity<?> disableAssociateActiveStatus(Authentication authentication, @PathVariable("associateId") Integer associateId) {
        Associates associate = associatesRepository.findById(associateId).orElseThrow();
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (!associate.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        associate.setActive(false);
        associatesRepository.save(associate);
        return ResponseEntity.status(HttpStatus.OK).body(ActiveInactiveResponse.builder().status(true).build());
    }

    @Transactional(rollbackOn = Exception.class)
    @PostMapping("/register")
    @Operation(description = "Create an associate")
    ResponseEntity<?> registerNewAssociate(Authentication authentication, @RequestBody AssociateWithReferralCreationRequest request) {
        CompanyUsers admin= companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Associates associates = AssociateCreationRequest.toAssociate(request.getAssociate(), admin.getCompany());
        associatesRepository.save(associates);
        MarketExec marketExec = request.getReferral() == null ? null : request.getReferral().getMarketingExecId() == null ? null : marketExecRepository.findById(request.getReferral().getMarketingExecId()).orElse(null);
        Referrals referral = Referrals.builder()
                .ipType(request.getReferral().getIpType())
                .company(admin.getCompany())
                .associate(associates)
                .referral(request.getReferral().getReferral())
                .tds(request.getReferral().getTds())
                .panNo(request.getReferral().getPanNo())
                .refMode(request.getReferral().getRefMode())
                .tdsField(request.getReferral().getTdsField())
                .nameInCheque(request.getReferral().getNameInCheque())
                .marketExec(marketExec)
                .build();
        Referrals savedReferral = referralsRepository.save(referral);

        List<GlobalReferrals> globalReferrals = globalReferralsRepository.findAll(
                GlobalReferralsSpecification.filterByCriteria(
                        savedReferral.getMarketExec() == null ? MarketExecType.UNCOVER : MarketExecType.COVER,
                        ReferralType.ASSOCIATE,
                        savedReferral.getCompany()
                )
        );

        referralManagementService.setGlobalReferralsForReferral(savedReferral.getId(), Set.copyOf(globalReferrals.stream().map(GlobalReferrals::getId).toList()));


        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{associateId}")
    @Operation(description = "Delete an associate")
    ResponseEntity<?> deleteAssociate(Authentication authentication, @PathVariable("associateId") Integer associateId) {
        Associates associate = associatesRepository.findById(associateId).orElseThrow();
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (!associate.getCompany().equals(user.getCompany())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        associatesRepository.delete(associate);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/")
    ResponseEntity<?> getAllAssociates(Authentication authentication, @RequestParam(value = "limit", defaultValue = "10") Integer limit, @RequestParam(value = "offset", defaultValue = "0") Integer offset, @RequestParam(value = "active", required = false) Boolean active) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        List<Associates> associates;
        if (active == null) {
            associates = associatesRepository.findByCompany(user.getCompany(), PageRequest.of(offset, limit)).getContent();
        } else if (active) {
            associates = associatesRepository.findByCompanyAndActive(user.getCompany(), true, PageRequest.of(offset, limit)).getContent();
        } else {
            associates = associatesRepository.findByCompanyAndActive(user.getCompany(), false, PageRequest.of(offset, limit)).getContent();
        }
        List<AssociateWithReferralInfoDTO> DTOs = associates.stream().map(x -> {
            Referrals referrals = referralsRepository.findReferralsByAssociate(x).isEmpty() ? null : referralsRepository.findReferralsByAssociate(x).getFirst();
            return AssociateWithReferralInfoDTO.from(x, referrals == null ? new ArrayList<>() : List.of(referrals));
        }).toList();
        return ResponseEntity.ok(DTOs);
    }

    @PutMapping("/{associateId}")
    @Operation(description = "Update an associate")
    ResponseEntity<?> updateAssociate(Authentication authentication, @PathVariable("associateId") Integer associateId, @RequestBody AssociateWithReferralCreationRequest request) {
        AssociateCreationRequest associateRequest = request.getAssociate();
        ReferralCreationRequest referralRequest = request.getReferral();
        Associates associate = associatesRepository.findById(associateId
        ).orElseThrow();
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        if (associateRequest != null) {
            if (!associate.getCompany().equals(user.getCompany())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            if (associateRequest.getAssociateProviderType() != null) associate.setAssociateProviderType(associateRequest.getAssociateProviderType());
            if (associateRequest.getName() != null) associate.setName(associateRequest.getName());
            if (associateRequest.getAlternativeName() != null) associate.setAlternativeName(associateRequest.getAlternativeName());
            if (associateRequest.getAddress() != null) associate.setAddress(associateRequest.getAddress());
            if (associateRequest.getCountry() != null) associate.setCountry(associateRequest.getCountry());
            if (associateRequest.getState() != null) associate.setState(associateRequest.getState());
            if (associateRequest.getDistrict() != null) associate.setDistrict(associateRequest.getDistrict());
            if (associateRequest.getCityOrVillage() != null) associate.setCityOrVillage(associateRequest.getCityOrVillage());
            if (associateRequest.getPincode() != null) associate.setPincode(associateRequest.getPincode());
            if (associateRequest.getMobileNo1() != null) associate.setMobileNo1(associateRequest.getMobileNo1());
            if (associateRequest.getMobileNo2() != null) associate.setMobileNo2(associateRequest.getMobileNo2());
            if (associateRequest.getEmailId() != null) associate.setEmailId(associateRequest.getEmailId());
            if (associateRequest.getContactPerson1Name() != null) associate.setContactPerson1Name(associateRequest.getContactPerson1Name());
            if (associateRequest.getContactPerson1Phone() != null) associate.setContactPerson1Phone(associateRequest.getContactPerson1Phone());
            if (associateRequest.getContactPerson1Position() != null) associate.setContactPerson1Position(associateRequest.getContactPerson1Position());
            if (associateRequest.getContactPerson1Sex() != null) associate.setContactPerson1Sex(associateRequest.getContactPerson1Sex());
            if (associateRequest.getContactPerson1Religion() != null) associate.setContactPerson1Religion(associateRequest.getContactPerson1Religion());
            if (associateRequest.getContactPerson2Name() != null) associate.setContactPerson2Name(associateRequest.getContactPerson2Name());
            if (associateRequest.getContactPerson2Phone() != null) associate.setContactPerson2Phone(associateRequest.getContactPerson2Phone());
            if (associateRequest.getContactPerson2Position() != null) associate.setContactPerson2Position(associateRequest.getContactPerson2Position());
            if (associateRequest.getContactPerson2Sex() != null) associate.setContactPerson2Sex(associateRequest.getContactPerson2Sex());
            if (associateRequest.getContactPerson2Religion() != null) associate.setContactPerson2Religion(associateRequest.getContactPerson2Religion());
            if (associateRequest.getAppointDate() != null) associate.setAppointDate(associateRequest.getAppointDate());
            if (associateRequest.getDefaultReportDeliveryPlace() != null) associate.setDefaultReportDeliveryPlace(associateRequest.getDefaultReportDeliveryPlace());
            if (associateRequest.getNameInBill() != null) associate.setNameInBill(associateRequest.getNameInBill());
            if (associateRequest.getSaleCredit() != null) associate.setSaleCredit(associateRequest.getSaleCredit());
            if (associateRequest.getSpecialRateProvided() != null) associate.setSpecialRateProvided(associateRequest.getSpecialRateProvided());
            if (associateRequest.getCreditLimit() != null) associate.setCreditLimit(associateRequest.getCreditLimit());
            if (associateRequest.getCreditLimitDuration() != null) associate.setCreditLimitDuration(associateRequest.getCreditLimitDuration());
            associatesRepository.save(associate);
        }

        if (referralRequest != null) {
            List<Referrals> referrals = referralsRepository.findReferralsByAssociate(associate);
            referralsRepository.saveAll(referrals.stream().peek(x-> {
                if (referralRequest.getReferral() != null) x.setReferral(referralRequest.getReferral());
                if (referralRequest.getRefMode() != null) x.setRefMode(referralRequest.getRefMode());
                if (referralRequest.getNameInCheque() != null) x.setNameInCheque(referralRequest.getNameInCheque());
                if (referralRequest.getPanNo() != null) x.setPanNo(referralRequest.getPanNo());
                if (referralRequest.getTdsField() != null) x.setTdsField(referralRequest.getTdsField());
                if (referralRequest.getTds() != null) x.setTds(referralRequest.getTds());
                if (referralRequest.getIpType() != null) x.setIpType(referralRequest.getIpType());
                if (referralRequest.getCalculationType() != null) x.setCalculationType(referralRequest.getCalculationType());
                if (referralRequest.getMarketingExecId() != null) {
                    MarketExec marketExec = marketExecRepository.findById(referralRequest.getMarketingExecId()).orElse(null);
                    x.setMarketExec(marketExec);
                }
                Referrals savedReferral =  referralsRepository.save(x);

                List<GlobalReferrals> globalReferrals = globalReferralsRepository.findAll(
                        GlobalReferralsSpecification.filterByCriteria(
                                savedReferral.getMarketExec() == null ? MarketExecType.UNCOVER : MarketExecType.COVER,
                                ReferralType.ASSOCIATE,
                                savedReferral.getCompany()
                        )
                );
                referralManagementService.setGlobalReferralsForReferral(savedReferral.getId(), Set.copyOf(globalReferrals.stream().map(GlobalReferrals::getId).toList()));
            }).toList());
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
