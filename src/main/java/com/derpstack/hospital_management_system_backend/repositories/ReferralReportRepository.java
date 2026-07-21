package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Referrals;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralReportRepository extends JpaRepository<Referrals, Integer> {

}
