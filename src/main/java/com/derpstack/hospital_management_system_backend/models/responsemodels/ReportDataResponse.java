package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.ReportEntryTree;
import com.derpstack.hospital_management_system_backend.dto.*;
import com.derpstack.hospital_management_system_backend.dto.testbooking.TestBookingRemarkDTO;
import com.derpstack.hospital_management_system_backend.entities.*;
import com.derpstack.hospital_management_system_backend.models.localmodels.AgeInfo;
import com.derpstack.hospital_management_system_backend.util.AgeCalculatorUtil;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.sql.Timestamp;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportDataResponse {
    String companyName;
    PatientInfoDTO patient;
    String referredBy;
    String referredByPosition;
    String associate;
    Timestamp billCreatedAt;
    Timestamp labReceivedAt;
    Timestamp sampleReceivedAt;
    Timestamp reportCreatedAt;
    String opdId;
    String billId;
    String departmentName;
    String corporateCode;
    List<ReceptionTestInfoWithReportDetailsDTO> sequenceReports;
    List<ReceptionTestInfoWithReportDetailsDTO> singlePageReports;
    List<ReceptionTestInfoWithReportDetailsDTO> formatBasedReports;
    CompanyUserMinimalInfoDTO verifiedBy;
    List<ReportDoctorApprovalResponse> doctorApprovals;

    public static ReportDataResponse fromEntries(TestBookings testBooking, List<ReceptionTestInfoWithReportDetailsDTO> tests, List<ReportDoctorApprovalResponse> doctorApprovals, String corporateCode) {
        return ReportDataResponse.builder()
                .companyName(testBooking.getCompany().getName())
                .patient(PatientInfoDTO.fromPatient(testBooking.getPatient()))
                .departmentName(tests.isEmpty() ? null : tests.getFirst().getDepartmentName())
                .associate(testBooking.getAssociate().getName())
                .corporateCode(corporateCode)
                .referredBy(testBooking.getReferredByPrimary() == null ? null : testBooking.getReferredByPrimary().getCompanyUser().getName())
                .referredByPosition(testBooking.getReferredByPrimary() == null ? null : testBooking.getReferredByPrimary().getPosition())
                .billCreatedAt(tests.isEmpty() ? null : testBooking.getCreatedAt())
                .labReceivedAt(tests.isEmpty() ? null : tests.getFirst().getReceivedByLabAt())
                .sampleReceivedAt(tests.isEmpty() ? null : tests.getFirst().getSampleCollectedAt())
                .reportCreatedAt(tests.isEmpty() ? null : tests.getFirst().getVerifiedAt())
                .singlePageReports(tests.stream().filter(x -> x.getSinglePageReport() && !x.getFormatBasedReport()).toList())
                .formatBasedReports(tests.stream().filter(ReceptionTestInfoWithReportDetailsDTO::getFormatBasedReport).toList())
                .sequenceReports(tests.stream()
                    .filter(x -> !x.getSinglePageReport() && !x.getFormatBasedReport())
                    .sorted(Comparator.comparing(ReceptionTestInfoWithReportDetailsDTO::getTestSequence, Comparator.nullsLast(Comparator.naturalOrder())))
                    .toList())
                .opdId(testBooking.getBookingId())
                .doctorApprovals(doctorApprovals)
                .billId(testBooking.getBillId())
                .build();
    }
}
