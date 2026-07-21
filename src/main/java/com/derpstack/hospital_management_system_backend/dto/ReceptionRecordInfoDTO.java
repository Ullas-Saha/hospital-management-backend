package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReceptionRecordInfoDTO {
    Integer id;
    String bookingId;
    String billId;
    PatientInfoDTO patient;
    List<ReceptionTestInfoDTO> tests;
    Double totalAmount;
    Double dueAmount;
    Double receivedAmount;
    String priority;

    public static ReceptionRecordInfoDTO fromRecordAndTests(Integer recordId, String priority, Patients patient, List<BookingRecordTests> tests, Double totalAmount, Double dueAmount, Double receivedAmount, String bookingId, String billId) {
        return ReceptionRecordInfoDTO.builder()
                .id(recordId)
                .totalAmount(totalAmount)
                .dueAmount(dueAmount)
                .priority(priority)
                .receivedAmount(receivedAmount)
                .patient(PatientInfoDTO.fromPatient(patient))
                .tests(tests.stream().map(ReceptionTestInfoDTO::fromTest).toList())
                .bookingId(bookingId)
                .billId(billId)
                .build();
    }
}
