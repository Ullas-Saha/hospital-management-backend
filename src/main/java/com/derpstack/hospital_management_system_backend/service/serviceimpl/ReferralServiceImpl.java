package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.GrossAndNetReffCalcOutput;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.RegularUserType;
import com.derpstack.hospital_management_system_backend.repositories.ReferralsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingTestsRepository;
import com.derpstack.hospital_management_system_backend.service.ReferralService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReferralServiceImpl implements ReferralService {
    ReferralsRepository referralsRepository;
    TestBookingTestsRepository testBookingTestsRepository;

    @Override
    public GrossAndNetReffCalcOutput calculateGrossNetReferralAmount(TestBookings bookings, RegularUserType userType) {
        List<Referrals> userReferrals = getAllUserReferrals(
                switch (userType) {
                    case ASSOCIATE -> bookings.getCollector().getId();
                    case DOCTOR -> bookings.getReferredByPrimary().getCompanyUser().getId();
                    case MARKETING_EXECUTIVE -> throw new UnsupportedOperationException();
                },
                userType
        );

        Set<GlobalReferrals> allGlobalReferrals = findAllWithGlobalReferrals(userReferrals);
        Set<SelfReferrals> allSelfReferrals = findAllSelfReferrals(userReferrals);

        Set<SelfReferrals> testReferrals = findTestReferrals(allSelfReferrals);
        Set<SelfReferrals> departmentReferrals = findDepartmentReferrals(allSelfReferrals);
        Set<SelfReferrals> subDepartmentReferrals = findSubDepartmentReferrals(allSelfReferrals);

        Set<SelfReferrals> matchedTestReferrals = new HashSet<>();
        Set<SelfReferrals> matchedSubDeptReferrals = new HashSet<>();
        Set<SelfReferrals> matchedDepartmentReferrals = new HashSet<>();

        List<Tests> bookedTests = testBookingTestsRepository
                .findTestBookingTestsByTestBooking(bookings).stream()
                .map(TestBookingTests::getTest)
                .toList();
        double grossReff = 0.0;
        double netReff = 0.0;

        for (Tests test : bookedTests) {
            matchedTestReferrals.addAll(testReferrals.stream()
                    .filter(referral -> referral.getTest() != null && referral.getTest().getId().equals(test.getId()))
                    .toList());

            matchedSubDeptReferrals.addAll(subDepartmentReferrals.stream()
                    .filter(referral ->
                            referral.getSubDepartment() != null &&
                                    test.getDepartment() != null &&
                                    referral.getSubDepartment().getId() == test.getDepartment().getId()
                    ).collect(Collectors.toSet()));

            matchedDepartmentReferrals.addAll(departmentReferrals.stream()
                    .filter(referral -> {
                        Departments department = referral.getDepartment();
                        while (department.getParent() != null) {
                            department = department.getParent();
                        }

                        return referral.getDepartment().getId() == department.getId();
                    })
                    .collect(Collectors.toSet()));
        }
        if (!matchedTestReferrals.isEmpty()) {
            for (SelfReferrals referral : matchedTestReferrals) {
                grossReff += referral.getValue() != null ? referral.getValue() : 0.0;
                netReff += referral.getValue() != null ? referral.getValue() : 0.0;
            }
            return calculateGrossNetFromGlobalReferrals(allGlobalReferrals, grossReff, netReff);
        } else if (!matchedSubDeptReferrals.isEmpty()) {
            for (SelfReferrals referral : matchedSubDeptReferrals) {
                grossReff += referral.getValue() != null ? referral.getValue() : 0.0;
                netReff += referral.getValue() != null ? referral.getValue() : 0.0;
            }
            return calculateGrossNetFromGlobalReferrals(allGlobalReferrals, grossReff, netReff);
        } else if (!matchedDepartmentReferrals.isEmpty()) {
            for (SelfReferrals referral : matchedDepartmentReferrals) {
                grossReff += referral.getValue() != null ? referral.getValue() : 0.0;
                netReff += referral.getValue() != null ? referral.getValue() : 0.0;
            }
            return calculateGrossNetFromGlobalReferrals(allGlobalReferrals, grossReff, netReff);
        } else {
            return calculateGrossNetFromGlobalReferrals(allGlobalReferrals, grossReff, netReff);
        }

    }

    private GrossAndNetReffCalcOutput calculateGrossNetFromGlobalReferrals(Set<GlobalReferrals> allGlobalReferrals, double grossReff, double netReff) {
        for (GlobalReferrals globalReferral : allGlobalReferrals) {
            grossReff += globalReferral.getValue() != null ? globalReferral.getValue() : 0.0;
            netReff += globalReferral.getValue() != null ? globalReferral.getValue() : 0.0;
        }

        return new GrossAndNetReffCalcOutput(grossReff, netReff);
    }

    private List<Referrals> getAllUserReferrals(Integer userId, RegularUserType userType) {
        return switch (userType) {
            case ASSOCIATE -> referralsRepository.findReferralsByAssociate_Id(userId);
            case DOCTOR -> referralsRepository.findReferralsByDoctor_Id(userId);
            case MARKETING_EXECUTIVE -> referralsRepository.findReferralsByMarketExec_Id(userId);
        };
    }

    private Set<GlobalReferrals> findAllWithGlobalReferrals(List<Referrals> userReferrals) {
        return userReferrals.stream()
                .map(Referrals::getGlobalReferrals)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    private Set<SelfReferrals> findAllSelfReferrals(List<Referrals> userReferrals) {
        return userReferrals.stream()
                .map(Referrals::getSelfReferrals)
                .filter(Objects::nonNull)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    private Set<SelfReferrals> findTestReferrals(Set<SelfReferrals> allReferrals) {
        return allReferrals.stream()
                .filter(referral -> referral.getTest() != null)
                .collect(Collectors.toSet());
    }

    private Set<SelfReferrals> findDepartmentReferrals(Set<SelfReferrals> allReferrals) {
        return allReferrals.stream()
                .filter(referral -> referral.getDepartment() != null)
                .collect(Collectors.toSet());
    }

    private Set<SelfReferrals> findSubDepartmentReferrals(Set<SelfReferrals> allReferrals) {
        return allReferrals.stream()
                .filter(referral -> referral.getSubDepartment() != null)
                .collect(Collectors.toSet());
    }
}
