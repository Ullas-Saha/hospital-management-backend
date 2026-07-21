package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.aggregrate.SingleDayMISAnalysisView;
import com.derpstack.hospital_management_system_backend.dto.mis.analytics.SingleDayMISAnalysis;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.DoctorWiseAppointmentSummary;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.SingleDoctorWiseAppointmentSummary;
import com.derpstack.hospital_management_system_backend.entities.Appointments;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;

public interface AppointmentsRepository extends JpaRepository<Appointments, Integer> {
    Page<Appointments> findByAppointmentTimeBetween(Timestamp appointmentTimeAfter, Timestamp appointmentTimeBefore, Pageable pageable);

    List<Appointments> findByCreatedAtBetweenAndPatient_Company(Timestamp createdAtAfter, Timestamp createdAtBefore, Companies patientCompany);
    @Query(value = """
            SELECT new com.derpstack.hospital_management_system_backend.dto.mis.businessreport.SingleDoctorWiseAppointmentSummary(
            d.id,
            cu.name,
            d.position,
            d.speciality,
            d.phone,
            SUM(a.billTotal),
            SUM(a.discount),
            SUM(a.netTotal),
            SUM(a.dueAmount),
            SUM(a.receivedAmount)
        )
        FROM TestBookings a
        JOIN a.referredByPrimary d
        JOIN CompanyUsers cu ON d.id = cu.id
        WHERE cu.company.id = ?1
          AND a.referredByPrimary IS NOT NULL
          AND a.createdAt >= ?2
          AND a.createdAt <= ?3
        GROUP BY d.id, cu.name, d.phone
    """)
    List<SingleDoctorWiseAppointmentSummary> getDoctorWiseSummary(Integer companyId, Timestamp appointmentTimeAfter, Timestamp appointmentTimeBefore);

    @Query(
            value = """
        SELECT DATE(a.created_at) AS datedFor, SUM(a.received_amount) AS revenue
        FROM appointments a
        JOIN patients p ON a.patient = p.id
        WHERE p.company_id = :companyId AND a.created_at BETWEEN :startDate AND :endDate
        GROUP BY DATE(a.created_at)
        ORDER BY DATE(a.created_at)
    """,
            nativeQuery = true
    )
    List<SingleDayMISAnalysisView> findDailyRevenueBetweenDates(
            @Param("companyId") Integer companyId,
            @Param("startDate") java.sql.Timestamp startDate,
            @Param("endDate") java.sql.Timestamp endDate
    );
}
