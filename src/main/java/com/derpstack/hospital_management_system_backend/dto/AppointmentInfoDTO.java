package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Appointments;
import com.derpstack.hospital_management_system_backend.entities.CompanyUsers;
import jakarta.persistence.ManyToOne;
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
public class AppointmentInfoDTO {
    Integer id;
    CompanyUserMinimalInfoDTO patient;
    Timestamp appointmentTime;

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

    CompanyUserMinimalInfoDTO refundedBy;
    Timestamp refundedAt;
    Double refundedAmount;
    String refundMode;
    Boolean refunded;

    public static AppointmentInfoDTO fromAppointments(Appointments appointments) {
        return AppointmentInfoDTO.builder()
                .id(appointments.getId())
                .patient(CompanyUserMinimalInfoDTO.builder().id(appointments.getPatient().getId()).name(appointments.getPatient().getName()).build())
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
                .refundedBy(
                        appointments.getRefundedBy() == null ? null : CompanyUserMinimalInfoDTO.builder()
                                .id(appointments.getRefundedBy().getId())
                                .email(appointments.getRefundedBy().getUserPass().getEmail())
                                .name(appointments.getRefundedBy().getName()).build()
                )
                .refundedAt(appointments.getRefundedAt())
                .refundMode(appointments.getRefundMode())
                .refundedAmount(appointments.getRefundedAmount())
                .refunded(appointments.getRefunded())
                .build();
    }

    public static List<AppointmentInfoDTO> fromAppointments(List<Appointments> appointments) {
        return appointments.stream()
                .map(AppointmentInfoDTO::fromAppointments)
                .toList();
    }
}
