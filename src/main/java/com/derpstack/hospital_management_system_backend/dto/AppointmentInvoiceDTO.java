package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Appointments;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.sql.Timestamp;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class AppointmentInvoiceDTO {
    Integer id;
    PatientInfoDTO patient;
    Timestamp appointmentTime;

    String bookingId;
    String billId;
    Double receivedAmount;
    Double totalAmount;
    Double discount;
    Double dueAmount;
    Double billTotal;
    Double discountAmount;
    Double netTotal;
    Double refundAmount;

    List<AppointmentDoctorInfoDTO> doctors;
    List<AppointmentPaymentsDto> payments;

    public static AppointmentInvoiceDTO fromAppointments(Appointments appointments) {
        return AppointmentInvoiceDTO.builder()
                .id(appointments.getId())
                .bookingId(appointments.getBookingId())
                .billId(appointments.getBillId())
                .patient(PatientInfoDTO.fromPatient(appointments.getPatient()))
                .appointmentTime(appointments.getAppointmentTime())
                .receivedAmount(appointments.getReceivedAmount())
                .totalAmount(appointments.getTotalAmount())
                .discount(appointments.getDiscount())
                .dueAmount(appointments.getDueAmount())
                .billTotal(appointments.getBillTotal())
                .discountAmount(appointments.getTestDiscountAmount())
                .doctors(appointments.getDoctors().stream().map(AppointmentDoctorInfoDTO::from).toList())
                .payments(appointments.getPayments().stream().map(AppointmentPaymentsDto::fromEntity).toList())
                .netTotal(appointments.getNetTotal())
                .refundAmount(appointments.getRefundAmount())
                .build();
    }

    public static List<AppointmentInvoiceDTO> fromAppointments(List<Appointments> appointments) {
        return appointments.stream()
                .map(AppointmentInvoiceDTO::fromAppointments)
                .toList();
    }
}
