package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDService;
import com.derpstack.hospital_management_system_backend.entities.IPDServiceChargeMappingWithAssociate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IPDServiceChargeMappingWithAssociateRepository extends JpaRepository<IPDServiceChargeMappingWithAssociate, Integer> {
    List<IPDServiceChargeMappingWithAssociate> findAllByService_Category_CompanyAndService(Companies company, IPDService ipdService);
    Page<IPDServiceChargeMappingWithAssociate> findAllByAssociate(Associates associate, Pageable pageable);
    List<IPDServiceChargeMappingWithAssociate> findAllByAssociateAndServiceIn(Associates associate, Collection<IPDService> services);
    Optional<IPDServiceChargeMappingWithAssociate> findAllByAssociateAndService(Associates associate, IPDService service);
    boolean existsByServiceAndAssociate(IPDService service, Associates associate);
}
