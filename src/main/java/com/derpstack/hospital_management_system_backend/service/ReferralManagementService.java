package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.GlobalReferrals;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.entities.SelfReferrals;
import com.derpstack.hospital_management_system_backend.enums.MarketExecType;
import com.derpstack.hospital_management_system_backend.enums.ReferralType;
import com.derpstack.hospital_management_system_backend.repositories.GlobalReferralsRepository;
import com.derpstack.hospital_management_system_backend.repositories.ReferralsRepository;
import com.derpstack.hospital_management_system_backend.repositories.SelfReferralsRepository;
import com.derpstack.hospital_management_system_backend.specifications.GlobalReferralsSpecification;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(rollbackOn = Exception.class)
public class ReferralManagementService {

    @Autowired
    private ReferralsRepository referralsRepository;
    
    @Autowired
    private GlobalReferralsRepository globalReferralsRepository;
    
    @Autowired
    private SelfReferralsRepository selfReferralsRepository;

    // Add Global Referrals to a Referral
    public void addReferralToGlobalReferral(Integer referralId) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));

        Specification<GlobalReferrals> spec = GlobalReferralsSpecification.filterByCriteria(
                referral.getMarketExec() == null? MarketExecType.UNCOVER : MarketExecType.COVER,
                referral.getDoctor() == null ? ReferralType.ASSOCIATE : ReferralType.DOCTOR,
                null
        );

        GlobalReferrals globalReferral = globalReferralsRepository.findAll(spec).stream().findFirst().orElseThrow(() -> new EntityNotFoundException("Global Referral not found for the given criteria"));
        
        if (referral.getGlobalReferrals() == null) {
            referral.setGlobalReferrals(new HashSet<>());
        }
        
        referral.getGlobalReferrals().add(globalReferral);
        referralsRepository.save(referral);
    }

    // Remove Global Referrals from a Referral
    public void removeGlobalReferralsFromReferral(Integer referralId, Set<Integer> globalReferralIds) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        if (referral.getGlobalReferrals() != null) {
            referral.getGlobalReferrals().removeIf(gr -> globalReferralIds.contains(gr.getId()));
            referralsRepository.save(referral);
        }
    }

    // Replace all Global Referrals for a Referral
    public void setGlobalReferralsForReferral(Integer referralId, Set<Integer> globalReferralIds) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        Set<GlobalReferrals> globalReferrals = globalReferralIds.stream()
            .map(id -> globalReferralsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Global Referral not found: " + id)))
            .collect(Collectors.toSet());
        
        referral.setGlobalReferrals(globalReferrals);
        referralsRepository.save(referral);
    }

    // Add Self Referrals to a Referral
    public void addSelfReferralsToReferral(Integer referralId, SelfReferrals selfReferral) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        Set<SelfReferrals> selfReferrals = Set.of(selfReferral);
        
        if (referral.getSelfReferrals() == null) {
            referral.setSelfReferrals(new HashSet<>());
        }
        
        referral.getSelfReferrals().addAll(selfReferrals);
        referralsRepository.save(referral);
    }

    // Remove Self Referrals from a Referral
    public void removeSelfReferralsFromReferral(Integer referralId, Set<Integer> selfReferralIds) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        if (referral.getSelfReferrals() != null) {
            referral.getSelfReferrals().removeIf(sr -> selfReferralIds.contains(sr.getId()));
            referralsRepository.save(referral);
        }
    }

    // Replace all Self Referrals for a Referral
    public void setSelfReferralsForReferral(Integer referralId, Set<Integer> selfReferralIds) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        Set<SelfReferrals> selfReferrals = selfReferralIds.stream()
            .map(id -> selfReferralsRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Self Referral not found: " + id)))
            .collect(Collectors.toSet());
        
        referral.setSelfReferrals(selfReferrals);
        referralsRepository.save(referral);
    }

    // Clear all relationships for a Referral
    public void clearAllReferralRelationships(Integer referralId) {
        Referrals referral = referralsRepository.findById(referralId)
            .orElseThrow(() -> new EntityNotFoundException("Referral not found"));
        
        if (referral.getGlobalReferrals() != null) {
            referral.getGlobalReferrals().clear();
        }
        if (referral.getSelfReferrals() != null) {
            referral.getSelfReferrals().clear();
        }
        
        referralsRepository.save(referral);
    }
}