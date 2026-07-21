package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.SelfReferrals;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SelfReferralsRepository extends JpaRepository<SelfReferrals, Integer>, JpaSpecificationExecutor<SelfReferrals> {
}
