package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.payments.ipd.CollectiveIpdPaymentDTO;
import com.derpstack.hospital_management_system_backend.dto.payments.ipd.IPDPaymentsDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.entities.IPDBilling;
import com.derpstack.hospital_management_system_backend.entities.IPDPayments;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDPaymentsCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.IPDAdmissionRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDBillingRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDPaymentsRepository;
import com.derpstack.hospital_management_system_backend.service.IPDBillingService;
import com.derpstack.hospital_management_system_backend.service.IPDPaymentsService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDPaymentsServiceImpl implements IPDPaymentsService {
    IPDPaymentsRepository ipdPaymentsRepository;
    IPDAdmissionRepository iPDAdmissionRepository;
    IPDBillingRepository iPDBillingRepository;

    @Override
    public CollectiveIpdPaymentDTO getCollectivePaymentsByAdmissionId(Integer admissionId) {
        IPDAdmission admission = iPDAdmissionRepository.findById(admissionId).orElseThrow();
        List<IPDPayments> payments = ipdPaymentsRepository.findByIpdAdmission(admission);
        return CollectiveIpdPaymentDTO.from(admission, payments);
    }

    @Override
    public IPDPaymentsDTO addPaymentsToAdmission(Integer admissionId, Companies company, IPDPaymentsCreationRequest request) {
        IPDAdmission admission = iPDAdmissionRepository.findById(admissionId).orElseThrow();

        IPDPayments payments = ipdPaymentsRepository.save(IPDPayments.builder()
                .ipdAdmission(admission)
                .paymentType(request.paymentType())
                .paymentMode(request.paymentMode())
                .paymentAmount(request.paymentAmount())
                .txnId(request.txnId())
                .company(company)
                .build());
        payments.setIpdAdmission(admission);
        IPDBilling billing = iPDBillingRepository.findByIpdAdmission_Id(admissionId).orElseThrow();
        Double currentDue = billing.getTotalDue() == null ? 0.0 : billing.getTotalDue();
        Double totalPaid = billing.getTotalPaid() == null ? 0.0 : billing.getTotalPaid();
        double newDue = currentDue - request.paymentAmount();
        double advance = billing.getAdvance() == null ? 0.0 : billing.getAdvance();
        if (newDue < 0) {
            advance += Math.abs(newDue);
            newDue = 0.0;
        }

        billing.setAdvance(advance);
        billing.setTotalPaid(totalPaid + request.paymentAmount());
        if (newDue >= 0){
            billing.setTotalDue(newDue);
        }

        iPDBillingRepository.save(billing);

        return IPDPaymentsDTO.from(ipdPaymentsRepository.save(payments));
    }
}
