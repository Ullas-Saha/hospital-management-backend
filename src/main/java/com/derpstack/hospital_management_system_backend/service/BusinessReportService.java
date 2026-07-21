package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.ReferralInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.mis.analytics.MISAnalysisReport;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.*;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;

import java.sql.Timestamp;

public interface BusinessReportService {
    MISAnalysisReport getMISAnalysisReport(Integer companyId, Timestamp startDate, Timestamp endDate);

    BusinessSummaryReport getBusinessSummaryReport(Integer companyId, Timestamp startDate, Timestamp endDate);

    BusinessTotal getBusinessTotal(Integer companyId, Integer testBookingId);

    BusinessTotal getBusinessTotalWithDoctor(Integer doctorId, Integer companyId);

    DoctorWiseReport getDoctorAppointmentReport(Integer companyId, Timestamp startDate, Timestamp endDate);

    DepartmentTestDueWrapper getTestDueSummary(Integer companyId, Timestamp start, Timestamp end);

    PaymentSummaryResponse getPaymentSummaryByCompany(Integer companyId, Timestamp start, Timestamp end);

    PaymentReportResponseDTO getPaymentsBetweenDates(Integer companyId, Timestamp from, Timestamp to);

    DueBookingsReportResponse getDueBookingsReport(Integer companyId, Timestamp from, Timestamp to);

    RefundReportResponseDTO getRefundReport(Integer companyId, Timestamp from, Timestamp to);

    DiscountReportDTO getDiscountReport(Integer companyId, Timestamp start, Timestamp end);

    PaymentSummaryResultDTO getPaymentSummaryGroupedByUser(Integer companyId, Timestamp start, Timestamp end);

    PaginatedResponse<ReferralInfoDTO> getReferralReport(Integer associateId, Integer doctorId, Timestamp start, Timestamp end, Integer companyId, Integer offset, Integer limit);
}
