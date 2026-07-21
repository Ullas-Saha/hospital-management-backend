package com.derpstack.hospital_management_system_backend.service;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.entities.TestBookingTests;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.repositories.ReferralsRepository;
import com.derpstack.hospital_management_system_backend.repositories.TestBookingTestsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class AssociateTestChargeCalculatorService {
    ReferralsRepository referralsRepository;
    TestBookingTestsRepository testBookingTestsRepository;

    public Double calculateTestCharge(TestBookings bookings) {
        Referrals referral = referralsRepository.findReferralsByAssociate(bookings.getCollector()).isEmpty() ? null : referralsRepository.findReferralsByAssociate(bookings.getCollector()).getFirst();

        if (referral == null) {
            throw new RuntimeException("Referral is null");
        }
        //TODO: Handle case where referral is null
//        if (referral.getRefValue() == null) {
//            return 0.0;
//        }

        if (!hasTestSpecificDiscount(bookings)) {
            Double payable = bookings.getPayable();
            if (payable == null) {
                return null;
            }

            //TODO: Handle case where payable is null
//            if (referralHasDiscountInPercentage(referral)) {
//                payable = payable - (payable * referral.getRefValue() / 100);
//            } else {
//                payable = payable - referral.getRefValue();
//            }
            return payable;
        }
        else {
            List<TestBookingTests> bookingTests = testBookingTestsRepository.findTestBookingTestsByTestBooking(bookings);
            double totalTestCharge = 0d;

            for (TestBookingTests bookingTest : bookingTests) {
                if (bookingTest.getDiscAmount() == null && bookingTest.getDiscPercentage() == null) {
                    totalTestCharge += bookingTest.getPayable();
                    continue;
                }

                if (bookingTest.getDiscAmount() != null) {
                    totalTestCharge += bookingTest.getPayable() - bookingTest.getDiscAmount();
                } else {
                    totalTestCharge += bookingTest.getPayable() - (bookingTest.getPayable() * bookingTest.getDiscPercentage() / 100);
                }
            }

            double netTotal;
            // TODO: Handle case where referral is null
//            if (referralHasDiscountInPercentage(referral)) {
//                netTotal = totalTestCharge - (totalTestCharge * referral.getRefValue() / 100);
//            } else {
//                netTotal = totalTestCharge - referral.getRefValue();
//            }

//            return netTotal;
            return totalTestCharge;
        }
    }

    public static Boolean hasTestSpecificDiscount(TestBookings bookings) {
        return bookings.getTestDiscountAmount() > 0;
    }

    //TODO: Uncomment and implement this method if needed
//    public static Boolean referralHasDiscountInPercentage(Referrals referral) {
//        return Objects.equals(referral.getReferralType(), "PERCENTAGE");
//    }
}
