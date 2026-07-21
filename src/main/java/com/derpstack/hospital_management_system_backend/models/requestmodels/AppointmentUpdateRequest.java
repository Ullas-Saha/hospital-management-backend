package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.sql.Timestamp;
import java.util.List;

@Getter
public class AppointmentUpdateRequest {
    Integer patientId;
    Timestamp appointmentTime;

    Double receivedAmount;
    Double totalAmount;
    Double discount;
    Double dueAmount;
    Double billTotal;
    Double discountAmount;
    Double netTotal;
    Double refundAmount;
    Double refundedAmount;
    String refundMode;
    List<AppointmentPaymentUpdateRequest> paymentMode;
    List<AppointmentDoctorUpdateRequest> doctors;
}
