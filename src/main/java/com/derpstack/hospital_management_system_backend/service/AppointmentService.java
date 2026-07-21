package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.AppointmentsAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.DoctorWiseReport;
import com.derpstack.hospital_management_system_backend.entities.AppointmentPayments;
import com.derpstack.hospital_management_system_backend.entities.Appointments;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.repositories.AppointmentsRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppointmentService {
    AppointmentsRepository appointmentsRepository;

    public AppointmentsAnalysisReport getAppointmentsAnalysisReport(Companies company, Timestamp startDate, Timestamp endDate) {
        List<Appointments> appointments = appointmentsRepository.findByCreatedAtBetweenAndPatient_Company(startDate, endDate, company);
        List<AppointmentPayments> cashPayments = new ArrayList<>();
        List<AppointmentPayments> cardPayments = new ArrayList<>();
        List<AppointmentPayments> onlinePayments = new ArrayList<>();

        appointments.forEach(appointment -> {
            appointment.getPayments().forEach(payment -> {
                switch (payment.getPaymentMode()) {
                    case "CASH" -> cashPayments.add(payment);
                    case "CARD" -> cardPayments.add(payment);
                    case "ONLINE" -> onlinePayments.add(payment);
                }
            });
        });

        return new AppointmentsAnalysisReport(
                appointments.size(),
                appointments.stream().filter(x -> x.getDueAmount() > 0).mapToDouble(Appointments::getDueAmount).sum(),
                appointments.stream().mapToDouble(Appointments::getNetTotal).sum(),
                cashPayments.stream().mapToDouble(AppointmentPayments::getAmount).sum(),
                cardPayments.stream().mapToDouble(AppointmentPayments::getAmount).sum(),
                onlinePayments.stream().mapToDouble(AppointmentPayments::getAmount).sum(),
                appointments.stream().mapToDouble(Appointments::getReceivedAmount).sum(),
                (int) appointments.stream().map(Appointments::getPatient).distinct().count()
        );
    }
}
