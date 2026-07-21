package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.IPDBillingDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Discounts;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.IPDBilling;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDBillingCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.DiscountsRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDAdmissionRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDBillingRepository;
import com.derpstack.hospital_management_system_backend.service.IPDBillingService;
import com.derpstack.hospital_management_system_backend.specifications.IPDBillingSpecification;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDBillingServiceImpl implements IPDBillingService {

    IPDBillingRepository ipdBillingRepository;
    IPDAdmissionRepository ipdAdmissionRepository;
    DiscountsRepository discountsRepository;

    @Override
    public PaginatedResponse<IPDBillingDTO> findByCriteria(@NonNull Companies company, Timestamp startDate, Timestamp endDate, Integer limit, Integer offset, Integer admissionId) {
        Specification<IPDBilling> specificationSpecification = IPDBillingSpecification.filterByCriteria(
                company,
                admissionId,
                startDate,
                endDate
        );
        Page<IPDBilling> page = ipdBillingRepository.findAll(specificationSpecification, PageRequest.of(offset, limit, Sort.by("createdAt").descending()));

        return new PaginatedResponse<>(
                page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getContent().stream().map(IPDBillingDTO::fromEntity).toList()
        );
    }

    @Override
    public IPDBilling findById(Integer id) {
        return ipdBillingRepository.findById(id).orElseThrow();
    }

    @Override
    public Optional<IPDBilling> findByAdmissionId(Integer id) {
        return ipdBillingRepository.findByIpdAdmission_Id(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IPDBilling createBill(IPDBillingCreationRequest request, @NonNull Integer admissionId, Companies company) {
        IPDAdmission admission = ipdAdmissionRepository.findById(admissionId).orElseThrow();
        if (request.discountId() != null) {
            Discounts discounts = discountsRepository.findById(request.discountId()).orElseThrow();

            IPDBilling ipdBilling = IPDBilling.builder()
                    .ipdAdmission(admission)
                    .company(company)
                    .discounts(discounts)
                    .grossBill(request.grossBill())
                    .itemDiscounts(request.itemDiscounts())
                    .subTotal(request.subTotal())
                    .overAllDiscount(request.overAllDiscount())
                    .totalBeforeTax(request.totalBeforeTax())
                    .taxAmount(request.taxAmount())
                    .netTotal(request.netTotal())
                    .roundOff(request.roundOff())
                    .totalPaid(request.totalPaid())
                    .totalDue(request.totalDue())
                    .advance(request.advance())
                    .build();

            IPDBilling saveBill = ipdBillingRepository.save(ipdBilling);
            saveBill.setGeneratedBillId(IdBuilderUtil.makeIPDBillId(saveBill));

            return saveBill;
        }

        IPDBilling ipdBilling = IPDBilling.builder()
                .ipdAdmission(admission)
                .discounts(null)
                .company(company)
                .grossBill(request.grossBill())
                .itemDiscounts(request.itemDiscounts())
                .subTotal(request.subTotal())
                .overAllDiscount(request.overAllDiscount())
                .totalBeforeTax(request.totalBeforeTax())
                .taxAmount(request.taxAmount())
                .netTotal(request.netTotal())
                .roundOff(request.roundOff())
                .totalPaid(request.totalPaid())
                .totalDue(request.totalDue())
                .build();

        IPDBilling saveBill = ipdBillingRepository.save(ipdBilling);
        saveBill.setGeneratedBillId(IdBuilderUtil.makeIPDBillId(saveBill));

        return saveBill;

    }

    @Override
    public IPDBilling updateBill(IPDBillingCreationRequest request, @NonNull Integer admissionId) {
        IPDBilling ipdBilling = ipdBillingRepository.findByIpdAdmission_Id(admissionId).orElseThrow();

        Discounts discounts = null;
        if (request.discountId() != null) {
            discounts = discountsRepository.findById(request.discountId()).orElseThrow();
        }

        ipdBilling.setDiscounts(discounts);
        if (request.grossBill() != null) ipdBilling.setGrossBill(request.grossBill());
        if (request.itemDiscounts() != null) ipdBilling.setItemDiscounts(request.itemDiscounts());
        if (request.subTotal() != null) ipdBilling.setSubTotal(request.subTotal());
        if (request.overAllDiscount() != null) ipdBilling.setOverAllDiscount(request.overAllDiscount());
        if (request.totalBeforeTax() != null) ipdBilling.setTotalBeforeTax(request.totalBeforeTax());
        if (request.taxAmount() != null) ipdBilling.setTaxAmount(request.taxAmount());
        if (request.netTotal() != null) ipdBilling.setNetTotal(request.netTotal());
        if (request.roundOff() != null) ipdBilling.setRoundOff(request.roundOff());
        if (request.totalPaid() != null) ipdBilling.setTotalPaid(request.totalPaid());
        if (request.totalDue() != null) ipdBilling.setTotalDue(request.totalDue());
        if (request.advance() != null) ipdBilling.setAdvance(request.advance());


        return ipdBillingRepository.save(ipdBilling);
    }

    @Override
    public void deleteById(Integer id) {

    }
}
