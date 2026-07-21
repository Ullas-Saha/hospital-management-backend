package com.derpstack.hospital_management_system_backend.controllers.v1;

import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import com.derpstack.hospital_management_system_backend.models.requestmodels.*;
import com.derpstack.hospital_management_system_backend.repositories.*;
import com.derpstack.hospital_management_system_backend.service.AppointmentService;
import com.derpstack.hospital_management_system_backend.util.IdBuilderUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(
        name = "Appointments Endpoints",
        description = "Appointments related endpoints used to manage appointments"
)
public class AppointmentController {
    DoctorsRepository doctorsRepository;
    PatientsRepository patientsRepository;
    AppointmentsRepository appointmentsRepository;
    AppointmentsPaymentsRepository appointmentsPaymentsRepository;
    AppointmentDoctorsRepository appointmentDoctorsRepository;
    SchedulesRepository schedulesRepository;
    CompanyUserRepository companyUserRepository;
    AppointmentService appointmentService;
    CancelledAppointmentBookingDoctorsRepository cancelledAppointmentsBookingDoctorRepository;

    @PostMapping("/")
    @Operation(summary = "Create a new appointment")
    public ResponseEntity<?> createAppointment(@RequestBody AppointmentCreationRequest appointmentCreationRequest, Authentication authentication) {
        if (appointmentCreationRequest.getPatientId() == null) {
            return ResponseEntity.badRequest().body("Patient ID is required");
        }
        if (appointmentCreationRequest.getAppointmentTime() == null) {
            return ResponseEntity.badRequest().body("Appointment date is required");
        }

        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Patients patient = patientsRepository.findById(appointmentCreationRequest.getPatientId()).orElseThrow();

        Appointments appointments = Appointments.fromAppointment(
                patient,
                appointmentCreationRequest.getAppointmentTime(),
                appointmentCreationRequest.getReceivedAmount(),
                appointmentCreationRequest.getTotalAmount(),
                appointmentCreationRequest.getDiscount(),
                appointmentCreationRequest.getDueAmount(),
                appointmentCreationRequest.getBillTotal(),
                appointmentCreationRequest.getDiscountAmount(),
                appointmentCreationRequest.getNetTotal(),
                appointmentCreationRequest.getRefundAmount()
        );
        Appointments savedAppointment = appointmentsRepository.save(appointments);
        savedAppointment.setBookingId(IdBuilderUtil.makeAppointmentBookingId(savedAppointment));
        savedAppointment.setBillId(IdBuilderUtil.makeReportBillId(savedAppointment.getId(), savedAppointment.getCreatedAt()));
        Appointments updatedAppointment = appointmentsRepository.save(savedAppointment);

        List<AppointmentPayments> appointmentPayments = appointmentCreationRequest.getPaymentMode()
                .stream().map(x ->
                        AppointmentPayments.builder()
                                .paymentType(PaymentType.PAYMENT)
                                .paymentMode(x.getPaymentMode())
                                .appointment(updatedAppointment)
                                .amount(x.getAmount())
                                .collectedBy(user)
                                .build()
                ).toList();

        List<AppointmentDoctors> appointmentDoctors = appointmentCreationRequest.getDoctors().stream().map(x -> {
            Schedules schedules = schedulesRepository.findByDoctorIdAndCompany(x.getDoctorId(), patient.getCompany()).orElseThrow();
            return AppointmentDoctors.builder()
                    .appointment(updatedAppointment)
                    .schedule(schedules)
                    .rate(x.getRate())
                    .discPercentage(x.getDiscPercentage())
                    .discAmount(x.getDiscAmount())
                    .payable(x.getPayable())
                    .associateCharge(x.getAssociateCharge())
                    .build();
        }).toList();

        appointmentDoctorsRepository.saveAll(appointmentDoctors);
        appointmentsPaymentsRepository.saveAll(appointmentPayments);

        appointmentDoctors.forEach(appointmentDoctor -> {updatedAppointment.getDoctors().add(appointmentDoctor);});
        appointmentPayments.forEach(appointmentPayment -> {updatedAppointment.getPayments().add(appointmentPayment);});

        return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.save(updatedAppointment)));
    }

    @GetMapping("/")
    @Operation(summary = "Get all appointments")
    public ResponseEntity<?> getAllAppointments(@RequestParam(value = "page", defaultValue = "0") int page,
                                                @RequestParam(value = "size", defaultValue = "10") int size,
                                                @RequestParam(required = false) Instant startTime,
                                                @RequestParam(required = false) Instant endTime) {
        if (startTime == null || endTime == null) {
            return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending())).getContent()));
        }
        else {
            return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.findByAppointmentTimeBetween(Timestamp.from(startTime), Timestamp.from(endTime), PageRequest.of(page, size, Sort.by("createdAt").descending())).getContent()));
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an appointment")
    public ResponseEntity<?> updateAppointment(@PathVariable Integer id, @RequestBody AppointmentUpdateRequest appointmentCreationRequest, Authentication authentication) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Appointments appointment = appointmentsRepository.findById(id).orElseThrow();
        List<AppointmentDoctors> appointmentDoctors = appointment.getDoctors();
        if (appointmentCreationRequest.getPatientId() != null) {
            Patients patient = patientsRepository.findById(appointmentCreationRequest.getPatientId()).orElseThrow();
            appointment.setPatient(patient);
        }
        if (appointmentCreationRequest.getAppointmentTime() != null) {
            appointment.setAppointmentTime(appointmentCreationRequest.getAppointmentTime());
        }

        if (appointmentCreationRequest.getReceivedAmount() != null) {
            appointment.setReceivedAmount(appointmentCreationRequest.getReceivedAmount());
        }
        if (appointmentCreationRequest.getTotalAmount() != null) {
            appointment.setTotalAmount(appointmentCreationRequest.getTotalAmount());
        }
        if (appointmentCreationRequest.getDiscount() != null) {
            appointment.setDiscount(appointmentCreationRequest.getDiscount());
        }
        if (appointmentCreationRequest.getDueAmount() != null) {
            appointment.setDueAmount(appointmentCreationRequest.getDueAmount());
        }
        if (appointmentCreationRequest.getBillTotal() != null) {
            appointment.setBillTotal(appointmentCreationRequest.getBillTotal());
        }
        if (appointmentCreationRequest.getDiscountAmount() != null) {
            appointment.setTestDiscountAmount(appointmentCreationRequest.getDiscountAmount());
        }
        if (appointmentCreationRequest.getNetTotal() != null) {
            appointment.setNetTotal(appointmentCreationRequest.getNetTotal());
        }
        if (appointmentCreationRequest.getRefundAmount() != null) {
            appointment.setRefundAmount(appointmentCreationRequest.getRefundAmount());
        }

        if (appointmentCreationRequest.getPaymentMode() != null) {
            for (AppointmentPaymentUpdateRequest payment : appointmentCreationRequest.getPaymentMode()) {
                if (payment.getId() != null) {
                    continue;
                }
                AppointmentPayments newPayment = AppointmentPayments.builder()
                        .paymentType(PaymentType.PAYMENT)
                        .collectedBy(user)
                        .appointment(appointment)
                        .paymentMode(payment.getPaymentMode())
                        .amount(payment.getAmount())
                        .build();
                appointment.getPayments().add(appointmentsPaymentsRepository.save(newPayment));
            }
        }

        if (appointmentCreationRequest.getDoctors() != null) {
            appointment.getDoctors().clear();
            for (AppointmentDoctorUpdateRequest doctor : appointmentCreationRequest.getDoctors()) {
                Schedules schedule = schedulesRepository.findByDoctorIdAndCompany(doctor.getDoctorId(), appointment.getPatient().getCompany()).orElseThrow();
                AppointmentDoctors appointmentDoctor = AppointmentDoctors.builder()
                        .appointment(appointment)
                        .schedule(schedule)
                        .rate(doctor.getRate())
                        .discPercentage(doctor.getDiscPercentage())
                        .discAmount(doctor.getDiscAmount())
                        .payable(doctor.getPayable())
                        .associateCharge(doctor.getAssociateCharge())
                        .build();
                appointment.getDoctors().add(appointmentDoctorsRepository.save(appointmentDoctor));
            }
        }
        return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.save(appointment)));
    }

    @PostMapping("/refund/{appointmentId}")
    @Operation(description = "Initiate refund for a appointment")
    ResponseEntity<?> initiateRefundForCancelledAppointment(@RequestBody TestBookingPaymentCreationRequest request,Authentication authentication, @PathVariable Integer appointmentId, @RequestBody RefundModeSetDTO refundModeSetDTO) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();

        Appointments appointment = appointmentsRepository.findById(appointmentId).orElseThrow();

        Double refundAmount = request.getAmount() == null ? appointment.getRefundAmount() : request.getAmount();

        AppointmentPayments refundPayment = AppointmentPayments.builder()
                .paymentType(PaymentType.REFUND)
                .appointment(appointment)
                .paymentMode(request.getPaymentMode())
                .amount(refundAmount)
                .collectedBy(companyUser)
                .build();

        appointmentsPaymentsRepository.save(refundPayment);

        appointment.setRefundedAmount(appointment.getRefundAmount());
        appointment.setRefunded(true);
        appointment.setRefundedAt(Timestamp.from(Instant.now()));
        appointment.setRefundedBy(companyUser);
        appointment.setRefundAmount(appointment.getRefundAmount() - refundAmount);
        appointment.setRefundMode(refundModeSetDTO.getRefundMode());
        appointmentsRepository.save(appointment);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/payments/{paymentId}")
    @Operation(summary = "Update an appointment payment")
    public ResponseEntity<?> updateAppointmentPayment(@PathVariable Integer paymentId, @RequestBody AppointmentPaymentCreationRequest appointmentPaymentCreationRequest) {
        AppointmentPayments payments = appointmentsPaymentsRepository.findById(paymentId).orElseThrow();
        if (appointmentPaymentCreationRequest.getPaymentMode() != null) {
            payments.setPaymentMode(appointmentPaymentCreationRequest.getPaymentMode());
        }
        if (appointmentPaymentCreationRequest.getAmount() != null) {
            payments.setAmount(appointmentPaymentCreationRequest.getAmount());
        }
        return ResponseEntity.ok(AppointmentPaymentsDto.fromEntity(appointmentsPaymentsRepository.save(payments)));
    }

    @DeleteMapping("/payments/{paymentId}")
    @Operation(summary = "Delete an appointment payment")
    public ResponseEntity<?> deleteAppointmentPayment(@PathVariable Integer paymentId) {
        AppointmentPayments payment = appointmentsPaymentsRepository.findById(paymentId).orElseThrow();
        appointmentsPaymentsRepository.delete(payment);
        return ResponseEntity.ok("Payment deleted successfully");
    }

    @PostMapping("/{appointmentId}/payments")
    @Operation(summary = "Create a new appointment payment")
    public ResponseEntity<?> createAppointmentPayment(@PathVariable Integer appointmentId, @RequestBody AppointmentPaymentCreationRequest appointmentPaymentCreationRequest, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Appointments appointment = appointmentsRepository.findById(appointmentId).orElseThrow();
        AppointmentPayments payment = AppointmentPayments.builder()
                .paymentType(PaymentType.PAYMENT)
                .appointment(appointment)
                .collectedBy(companyUser)
                .paymentMode(appointmentPaymentCreationRequest.getPaymentMode())
                .amount(appointmentPaymentCreationRequest.getAmount())
                .build();
        return ResponseEntity.ok(AppointmentPaymentsDto.fromEntity(appointmentsPaymentsRepository.save(payment)));
    }

    @PostMapping("/{appointmentId}/doctors/{doctorId}")
    @Operation(summary = "Add a doctor to an appointment")
    public ResponseEntity<?> createAppointmentDoctor(@PathVariable Integer appointmentId, @PathVariable Integer doctorId, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Appointments appointment = appointmentsRepository.findById(appointmentId).orElseThrow();
        List<AppointmentDoctors> doctors = appointmentDoctorsRepository.findByAppointment(appointment);
        if (doctors.stream().noneMatch(x -> x.getSchedule().getDoctor().getId().equals(doctorId))) {
            Schedules schedule = schedulesRepository.findByDoctorIdAndCompany(doctorId, companyUser.getCompany()).orElseThrow();
            AppointmentDoctors appointmentDoctor = AppointmentDoctors.builder()
                    .appointment(appointment)
                    .schedule(schedule)
                    .build();
            appointmentDoctorsRepository.save(appointmentDoctor);
        }
        return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.save(appointment)));
    }

    @PostMapping("/cancel")
    @Operation(summary = "Delete a doctor from an appointment")
    public ResponseEntity<?> deleteAppointmentDoctor(@RequestBody DoctorCancellationRequest request, Authentication authentication) {
        CompanyUsers companyUser = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        Appointments appointment = appointmentsRepository.findById(request.getAppointmentId()).orElseThrow();
        List<AppointmentDoctors> doctors = appointmentDoctorsRepository.findByAppointment(appointment);
        if (doctors.isEmpty()) {
            return ResponseEntity.badRequest().body("No doctors found for this appointment");
        }
        if (request.getReason() == null || request.getReason().isEmpty()) {
            return ResponseEntity.badRequest().body("Cancellation reason is required");
        }
        for (AppointmentDoctors doctor : doctors) {
            if (doctor.getSchedule().getDoctor().getId().equals(request.getDoctorId())) {
                double testAmountAfterDiscount = doctor.getDiscPercentage() != 0 ?
                        doctor.getRate() * doctor.getDiscPercentage() / 100 : doctor.getDiscAmount();
                double doctorPayable = doctor.getPayable() == null? 0 : doctor.getPayable();
                double newBillTotal = appointment.getBillTotal() - doctor.getRate();
                double newTestDiscountAmount = appointment.getTestDiscountAmount() - testAmountAfterDiscount;
                double newNetTotal = appointment.getNetTotal() - doctorPayable;
                double newTotalAmount = appointment.getTotalAmount() - doctorPayable;
                double newRefundAmount = appointment.getRefundAmount() == null ? 0 : appointment.getRefundAmount();
                double existingDue = appointment.getDueAmount() == null ? 0 : appointment.getDueAmount();
                double newDueAmount = existingDue - doctorPayable;
                double newReceivedAmount = appointment.getReceivedAmount();

                if (existingDue == 0) {
                    newRefundAmount += doctorPayable;
//             newReceivedAmount -= testPayable;
                    newDueAmount = 0;
                } else if (newReceivedAmount == 0) {
                    newDueAmount = existingDue - doctorPayable;
                }

                if (newDueAmount < 0) {
                    newRefundAmount += Math.abs(newDueAmount);
                    newDueAmount = 0;
                }

                appointment.getDoctors().remove(doctor);

                appointment.setBillTotal(newBillTotal);
                appointment.setTestDiscountAmount(newTestDiscountAmount);
                appointment.setNetTotal(newNetTotal);
                appointment.setTotalAmount(newTotalAmount);
                appointment.setDueAmount(newDueAmount);
                appointment.setRefundAmount(newRefundAmount);
                appointment.setRefundedAmount(newRefundAmount);
                appointment.setReceivedAmount(newReceivedAmount);

                appointment = appointmentsRepository.save(appointment);
                appointmentDoctorsRepository.delete(doctor);

                CancelledAppointmentBookingDoctors cancelledDoctor = CancelledAppointmentBookingDoctors.builder()
                        .appointment(appointment)
                        .patient(appointment.getPatient())
                        .doctor(doctor.getSchedule().getDoctor())
                        .reason(request.getReason())
                        .cancelledBy(companyUser)
                        .build();
                cancelledAppointmentsBookingDoctorRepository.save(cancelledDoctor);
            }
        }
        return ResponseEntity.ok(AppointmentInfoDTO.fromAppointments(appointmentsRepository.save(appointment)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an appointment")
    public ResponseEntity<?> deleteAppointment(@PathVariable Integer id) {
        Appointments appointment = appointmentsRepository.findById(id).orElseThrow();
        appointmentsRepository.delete(appointment);
        return ResponseEntity.ok("Appointment deleted successfully");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an appointment by ID with patient details for invoice")
    public ResponseEntity<?> getInvoiceOfAppointment(@PathVariable Integer id) {
        Appointments appointment = appointmentsRepository.findById(id).orElseThrow();
        return ResponseEntity.ok(AppointmentInvoiceDTO.fromAppointments(appointment));
    }

    @GetMapping("/doctors")
    @Operation(summary = "Get all doctors for an appointment")
    public ResponseEntity<?> getAllDoctorsForAppointment(@RequestParam(value = "page", defaultValue = "0") int page,
                                                         @RequestParam(value = "size", defaultValue = "10") int size, Authentication authentication) {
        return ResponseEntity.ok(schedulesRepository.findAll(PageRequest.of(page, size)).getContent().stream().map(x -> ScheduleDTO.fromEntity(x, x.getEntries().stream().map(ScheduleEntryDTO::fromEntity).toList())).toList());
    }

    @GetMapping("/doctors/cancelled/{appointmentId}")
    @Operation(summary = "Get all cancelled doctors for an appointment")
    public ResponseEntity<?> getCancelledDoctorsForAppointment(@PathVariable Integer appointmentId) {
        Appointments appointment = appointmentsRepository.findById(appointmentId).orElseThrow();
        List<CancelledAppointmentBookingDoctors> cancelledDoctors = cancelledAppointmentsBookingDoctorRepository.findByAppointment(appointment);
        return ResponseEntity.ok(cancelledDoctors.stream().map(SingleCancelledDoctorsInfoDTO::fromEntity).toList());
    }

    @GetMapping("/analysis")
    @Operation(summary = "Get appointments analysis report")
    public ResponseEntity<?> getAppointmentsAnalysisReport(Authentication authentication, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "1900-01-01T00:00:00Z", required = false) Instant startDate, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) @RequestParam(defaultValue = "3000-01-01T00:00:00Z", required = false) Instant endDate) {
        CompanyUsers user = companyUserRepository.findCompanyUsersByUserPass_Username(authentication.getName()).orElseThrow();
        return ResponseEntity.ok(appointmentService.getAppointmentsAnalysisReport(user.getCompany(), Timestamp.from(startDate), Timestamp.from(endDate)));
    }
}
