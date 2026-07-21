package com.derpstack.hospital_management_system_backend.dto.mis.businessreport;

import com.derpstack.hospital_management_system_backend.entities.TestBookingPayments;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BusinessReportEntry {
    String patient;
    String ageSex;
    String id;
    Date bookingDate;
    String billNo;
    String refDoc;
    String refAssociate;
    Double grossBill;
    Double discount;
    Double netBill;
    Double paid;
    Double byCash;
    Double byCard;
    Double byOnline;
    Double due;
    Double totalRate;
    String initial;
    List<PatientTestData> tests;

    public static BusinessReportEntry fromEntity(TestBookings booking, List<TestBookingPayments> payments, List<PatientTestData> tests) {
        return BusinessReportEntry.builder()
                .patient(booking.getPatient().getName())
                .ageSex(booking.getPatient().getAge() + "/" + booking.getPatient().getGender())
                .id(IdBuilderUtil.makeReportBookingId(booking))
                .bookingDate(booking.getCreatedAt())
                .billNo(IdBuilderUtil.makeReportBillId(booking.getId(), booking.getCreatedAt()))
                .refDoc(booking.getReferredByPrimary() == null ? "" : booking.getReferredByPrimary().getCompanyUser().getName())
                .refAssociate(booking.getCollector() == null ? "" : booking.getCollector().getName())
                .grossBill(booking.getGrossTotal())
                .discount(tests.stream().mapToDouble(PatientTestData::getDiscount).sum())
                .totalRate(tests.stream().filter(x-> x.getRate() != null).mapToDouble(PatientTestData::getRate).sum())
                .netBill(booking.getNetTotal())
                .paid(booking.getReceivedAmount())
                .byCash(IdBuilderUtil.getPaymentByMode(payments, "CASH").map(TestBookingPayments::getAmount).orElse(0.0))
                .byCard(IdBuilderUtil.getPaymentByMode(payments, "CARD").map(TestBookingPayments::getAmount).orElse(0.0))
                .byOnline(IdBuilderUtil.getPaymentByMode(payments, "ONLINE").map(TestBookingPayments::getAmount).orElse(0.0))
                .due(booking.getDueAmount())
                .initial(booking.getPatient().getInitial().getInitial())
                .tests(tests)
                .build();
    }
}
