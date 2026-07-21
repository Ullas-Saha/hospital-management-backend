package com.derpstack.hospital_management_system_backend.util;

import com.derpstack.hospital_management_system_backend.entities.*;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class IdBuilderUtil {

    public static String makeReportBookingId(TestBookings booking) {
        return makeId("OPD", booking.getId(), booking.getCreatedAt());
    }

    public static String makeAppointmentBookingId(Appointments appointment) {
        return makeId("APT", appointment.getId(), appointment.getCreatedAt());
    }

    public static String makeReportBillId(Integer id, Timestamp createdAt) {
        return makeId("BIL", id, createdAt);
    }

    public static String makePatientId(Patients patient) {
        return makeId("REG", patient.getId(), patient.getCreatedAt());
    }

    public static String makeAdmissionId(IPDAdmission ipdAdmission) {
        return makeId("ADM", ipdAdmission.getId(), ipdAdmission.getCreatedAt());
    }

    public static String makeIPDBillId(IPDBilling ipdBilling) {
        return makeId("BILL/IPD/", ipdBilling.getId(), ipdBilling.getCreatedAt());
    }

    public static String makePaymentId(IPDBilling ipdBilling) {
        return makeId("BILL/TXN/", ipdBilling.getId(), ipdBilling.getCreatedAt());
    }

    private static String makeId(String prefix, int id, Timestamp createdAt) {
        String paddedId = String.format("%010d", id);

        Date date = new Date(createdAt.getTime());
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        int year = cal.get(java.util.Calendar.YEAR);
        int month = cal.get(java.util.Calendar.MONTH);

        int fyStart, fyEnd;
        if (month < 3) {
            fyStart = year - 1;
            fyEnd = year;
        } else {
            fyStart = year;
            fyEnd = year + 1;
        }
        String fy = String.format("%02d-%02d", fyStart % 100, fyEnd % 100);

        return prefix + paddedId + "_" + fy;
    }

    public static Optional<TestBookingPayments> getPaymentByMode(List<TestBookingPayments> payments, String mode) {
        return payments.stream()
                .filter(payment -> payment.getPaymentMode().equalsIgnoreCase(mode))
                .findFirst();
    }
}
