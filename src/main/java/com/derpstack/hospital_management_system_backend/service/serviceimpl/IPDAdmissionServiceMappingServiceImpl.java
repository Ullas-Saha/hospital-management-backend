package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.IPDAdmissionServiceDTO;
import com.derpstack.hospital_management_system_backend.dto.IPDServiceDTO;
import com.derpstack.hospital_management_system_backend.dto.IPDServiceMappingIdDTO;
import com.derpstack.hospital_management_system_backend.dto.TestMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.IPDServiceMappingServiceType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDAdmissionServiceAdditionRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.SingleIPDAdmissionServiceAdditionRequest;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.IPDAdmissionServiceMappingService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDAdmissionServiceMappingServiceImpl implements IPDAdmissionServiceMappingService {
    IPDAdmissionServiceMappingRepository ipdAdmissionServiceMappingRepository;
    IPDAdmissionRepository iPDAdmissionRepository;
    TestsRepository testsRepository;
    private final IPDServiceRepository iPDServiceRepository;
    private final AssociatesRepository associatesRepository;
    private final IPDServiceChargeMappingWithAssociateRepository iPDServiceChargeMappingWithAssociateRepository;
    private final TestChargesRepository testChargesRepository;
    private final IPDBillingRepository iPDBillingRepository;

    @Override
    public IPDAdmissionServiceDTO findAllByAdmissionId(@NonNull Integer admissionId) {
        IPDAdmission admission = iPDAdmissionRepository.findById(admissionId).orElseThrow();
        return IPDAdmissionServiceDTO.from(ipdAdmissionServiceMappingRepository.findIPDAdmissionServiceMappingByAdmission(admission));
    }

    @Override
    public IPDAdmissionServiceDTO addServicesToAdmission(@NonNull IPDAdmissionServiceAdditionRequest request, @NonNull Integer admissionId, @NonNull CompanyUsers user) {
        IPDAdmission admission = iPDAdmissionRepository.findById(admissionId).orElseThrow();
        List<IPDAdmissionServiceMapping> ipdServiceMappings = getServiceMappings(request.ipdServiceIds(), admission, IPDServiceMappingServiceType.IPD, user);

        List<IPDAdmissionServiceMapping> diagnosticServiceMappings = getServiceMappings(request.diagnosticServiceIds(), admission, IPDServiceMappingServiceType.NORMAL, user);

        List<IPDAdmissionServiceMapping> newList = new ArrayList<>();

        newList.addAll(ipdServiceMappings);
        newList.addAll(diagnosticServiceMappings);

        List<IPDAdmissionServiceMapping> savedMappings = ipdAdmissionServiceMappingRepository.saveAll(newList);

        admission.getIpdServices().addAll(savedMappings);
        iPDAdmissionRepository.save(admission);

        return  IPDAdmissionServiceDTO.from(savedMappings);
    }

    @Override
    public void removeServiceFromAdmission(@NonNull Integer mappingId) {
        IPDAdmissionServiceMapping mapping = ipdAdmissionServiceMappingRepository.findById(mappingId).orElseThrow();

        IPDAdmission admission = mapping.getAdmission();
        admission.getIpdServices().remove(mapping);

        iPDAdmissionRepository.save(admission);

        ipdAdmissionServiceMappingRepository.delete(mapping);
    }

    @Override
    public List<IPDServiceMappingIdDTO<?>> changeAndRemoveServicesAccordingToAssociate(@NonNull Integer admissionId, @NonNull Integer associateId, Boolean draftMode) {
        IPDAdmission admission = iPDAdmissionRepository.findById(admissionId).orElseThrow();
        Associates associate = associatesRepository.findById(associateId).orElseThrow();
        List<IPDAdmissionServiceMapping> mappings = ipdAdmissionServiceMappingRepository.findIPDAdmissionServiceMappingByAdmission(admission);

        List<IPDServiceMappingIdDTO<?>> comparedMappings = new ArrayList<>();

        for (IPDAdmissionServiceMapping mapping: mappings) {
            if (mapping.getDiagnosticService() != null) {
                Optional<TestCharges> charge = testChargesRepository.findByAssociateAndTests(associate, mapping.getDiagnosticService());
                if (charge.isEmpty()) {
                    if (!draftMode) {
                        ipdAdmissionServiceMappingRepository.delete(mapping);
                    }
                    continue;
                }

                if (!draftMode) {
                    mapping.setRate(charge.get().getChargeAmount());
                    calculateDiscountAndPayable(mapping);
                }
                comparedMappings.add(IPDServiceMappingIdDTO.from(mapping, TestMinimalInfoDTO.from(mapping.getDiagnosticService(), mapping.getBookedBy()), charge.get().getChargeAmount()));
            } else if (mapping.getIpdService() != null) {
                Optional<IPDServiceChargeMappingWithAssociate> charge = iPDServiceChargeMappingWithAssociateRepository.findAllByAssociateAndService(associate, mapping.getIpdService());
                if (charge.isEmpty()) {
                    if (!draftMode) {
                        ipdAdmissionServiceMappingRepository.delete(mapping);
                    }
                    continue;
                }
                if (!draftMode) {
                    mapping.setRate(charge.get().getAmount());
                    calculateDiscountAndPayable(mapping);
                }

                comparedMappings.add(IPDServiceMappingIdDTO.from(mapping, IPDServiceDTO.from(mapping.getIpdService(), mapping.getRate(), mapping.getBookedBy()), charge.get().getAmount()));
            }
        }

        if (!draftMode) {
            admission.setAssociates(associate);
        }

        IPDBilling billing = iPDBillingRepository.findByIpdAdmission_Id(admissionId).orElseThrow();

        double newGross = comparedMappings.stream().mapToDouble(IPDServiceMappingIdDTO::getRate).sum();
        billing.setGrossBill(newGross);
        double itemDiscounts = comparedMappings.stream().mapToDouble((x)-> Math.abs((x.getRate() * x.getQyt()) - x.getPayable())).sum();
        billing.setItemDiscounts(itemDiscounts);

        billing.setSubTotal(newGross - itemDiscounts);

        Discounts appliedDiscount = billing.getDiscounts();
        double overAllDiscount;
        if (appliedDiscount != null) {
            overAllDiscount = (appliedDiscount.getPercentage() / 100) * billing.getSubTotal();
        } else {
            overAllDiscount = 0;
        }
        billing.setOverAllDiscount(overAllDiscount);
        billing.setNetTotal(billing.getSubTotal() - overAllDiscount);
        billing.setTotalBeforeTax(billing.getSubTotal() - overAllDiscount);
        IPDBilling savedBilling = iPDBillingRepository.save(billing);

//        if (savedBilling.getNetTotal() < savedBilling.getTotalPaid()) {
//            savedBilling.setAdvance(savedBilling.getTotalPaid() - savedBilling.getNetTotal());
//            savedBilling.setTotalPaid(savedBilling.getNetTotal());
//            savedBilling.setTotalDue(0.0);
//            iPDBillingRepository.save(savedBilling);
//        } else {
//            savedBilling.setTotalDue(savedBilling.getNetTotal() - savedBilling.getTotalPaid());
//            savedBilling.setAdvance(0.0);
//            iPDBillingRepository.save(savedBilling);
//        }

        return comparedMappings;
    }

    private void calculateDiscountAndPayable(IPDAdmissionServiceMapping mapping) {
        double temp = mapping.getRate() * mapping.getQyt();
        double discountAmount = mapping.getDiscAmount() == null ? (mapping.getDiscPercentage() / 100 ) * temp : mapping.getDiscAmount();
        mapping.setPayable(temp - discountAmount);
        ipdAdmissionServiceMappingRepository.save(mapping);
    }

    private List<IPDAdmissionServiceMapping> getServiceMappings(List<SingleIPDAdmissionServiceAdditionRequest> request, IPDAdmission admission, IPDServiceMappingServiceType type, CompanyUsers user) {
        return request.stream()
                .map(service -> IPDAdmissionServiceMapping.builder()
                        .admission(admission)
                        .diagnosticService(service.serviceId() == null ? null : type == IPDServiceMappingServiceType.NORMAL ? testsRepository.findById(service.serviceId()).orElse(null) : null)
                        .ipdService(service.serviceId() == null ? null : type == IPDServiceMappingServiceType.IPD ? iPDServiceRepository.findById(service.serviceId()).orElse(null) : null)
                        .rate(service.rate())
                        .discPercentage(service.discPercentage())
                        .discAmount(service.discAmount())
                        .payable(service.payable())
                        .qyt(service.qyt())
                        .bookedBy(user)
                        .dateOfBooking(service.dateOfBooking())
                        .build()
                ).toList();
    }

}

