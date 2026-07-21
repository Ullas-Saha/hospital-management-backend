package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Associates;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Doctors;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ReferralsRepository extends JpaRepository<Referrals, Integer>, JpaSpecificationExecutor<Referrals> {
    Page<Referrals> findByCompany(Companies company, Pageable pageable);

    List<Referrals> findReferralsByAssociate(Associates associate);
    List<Referrals> findReferralsByAssociate_Id(Integer associateId);
    List<Referrals> findReferralsByDoctor_Id(Integer associate);
    List<Referrals> findReferralsByDoctor(Doctors associate);

    List<Referrals> findReferralsByMarketExec_Id(Integer marketExecId);
    List<Referrals> findReferralsByAssociate_(Associates associate);
}
