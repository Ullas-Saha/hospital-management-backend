package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.aggregrate.BookingAggregate;
import com.derpstack.hospital_management_system_backend.aggregrate.SingleDayMISAnalysisView;
import com.derpstack.hospital_management_system_backend.dto.mis.analytics.SingleDayMISAnalysis;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.DueBookingDTO;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.PatientRefundSummaryDTO;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.entities.Referrals;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

public interface TestBookingsRepository extends JpaRepository<TestBookings, Integer>, JpaSpecificationExecutor<TestBookings> {
    Optional<TestBookings> findByBookingId(String bookingId);
    Page<TestBookings> findTestBookingsByPatientAndCompany(@NotNull Patients patient, @NotNull Companies company, Pageable pageable);

    Page<TestBookings> findTestBookingsByCompanyAndCreatedAtBetween(Companies company, Timestamp createdAtAfter, Timestamp createdAtBefore, Pageable pageable);

    List<TestBookings> findTestBookingsByCompanyAndCreatedAtBetween(Companies company, Timestamp createdAtAfter, Timestamp createdAtBefore);
    List<TestBookings> findTestBookingsByCompany(Companies company);
    List<TestBookings> findTestBookingsByCreatedAtBetweenAndCompany(Timestamp createdAtAfter, Timestamp createdAtBefore, Companies companies);
    @Query("SELECT SUM(t.grossTotal) as grossTotal, " +
            "SUM(t.discount) as discountAmount, " +
            "SUM(t.discPercentage) as discountPercentage," +
            "SUM(t.netTotal) as netTotal, " +
            "SUM(t.receivedAmount) as receivedAmount, " +
            "SUM(t.dueAmount) as dueAmount " +
            "FROM TestBookings t " +
            "WHERE t.company.id = :companyId AND t.id = :bookingId")
    BookingAggregate calculateBookingAggregatesByBookingId(Integer companyId, Integer bookingId);

    @Query("SELECT SUM(t.grossTotal) as grossTotal, " +
            "SUM(t.discount) as discount, " +
            "SUM(t.netTotal) as netTotal, " +
            "SUM(t.receivedAmount) as receivedAmount, " +
            "SUM(t.dueAmount) as dueAmount " +
            "FROM TestBookings t " +
            "WHERE t.company.id = :companyId")
    BookingAggregate calculateBookingAggregates(Integer companyId);

    @Query("SELECT SUM(t.grossTotal) as grossTotal, " +
            "SUM(t.discount) as discount, " +
            "SUM(t.netTotal) as netTotal, " +
            "SUM(t.receivedAmount) as receivedAmount, " +
            "SUM(t.dueAmount) as dueAmount " +
            "FROM TestBookings t " +
            "WHERE t.company.id = :companyId AND t.referredByPrimary IS NOT NULL AND t.referredByPrimary.id = :doctorId")
    BookingAggregate calculateBookingAggregatesForDoctor(Integer companyId, Integer doctorId);

    @Query("""
    SELECT new com.derpstack.hospital_management_system_backend.dto.mis.businessreport.DueBookingDTO(
        b.bookingId,
        b.billId,
        b.createdAt,
        b.dueAmount,
        b.patient.name,
        COALESCE(b.referredByPrimary.companyUser.name, ''),
        COALESCE(b.associate.name, '')
    )
    FROM TestBookings b
    WHERE b.company.id = :companyId AND b.createdAt BETWEEN :startDate AND :endDate
      AND b.dueAmount > 0 ORDER BY b.createdAt DESC
""")
    List<DueBookingDTO> findDueBookingsBetweenDates(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate
    );

    @Query("""
    SELECT SUM(b.dueAmount)
    FROM TestBookings b
    WHERE b.company.id = :companyId AND b.createdAt BETWEEN :startDate AND :endDate
      AND b.dueAmount > 0
""")
    Double findTotalDueBetweenDates(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate
    );

    @Query("""
    SELECT SUM(b.netTotal)
    FROM TestBookings b
    WHERE b.company.id = :companyId AND b.createdAt BETWEEN :startDate AND :endDate
""")
    Double findTotalPaidBetween(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate
    );

    @Query("""
    SELECT new com.derpstack.hospital_management_system_backend.dto.mis.businessreport.PatientRefundSummaryDTO(
        b.patient.name,
        b.patient.regId,
        p.amount,
        p.collectedBy.name,
        b.createdAt
    )
    FROM TestBookingPayments p
    JOIN p.testBooking b
    LEFT JOIN p.collectedBy eb
    WHERE b.company.id = :companyId AND p.createdAt BETWEEN :startDate AND :endDate
    ORDER BY p.createdAt DESC
""")
    List<PatientRefundSummaryDTO> findPaymentsWithPatientAndEnteredBy(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate
    );

    @Query("""
    SELECT SUM(b.refundAmount)
    FROM TestBookings b
    WHERE b.company.id = :companyId AND b.createdAt BETWEEN :startDate AND :endDate
      AND b.refundAmount > 0
""")
    Double findTotalRefundAmountBetweenDates(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate
    );

    @Query("""
    SELECT b
    FROM TestBookings b
    WHERE b.company.id = :companyId AND (b.discount > 0 OR b.discPercentage > 0) AND b.createdAt BETWEEN :start AND :end
    ORDER BY b.createdAt DESC
""")
    List<TestBookings> findBookingsWithDiscountsBetween(
            @Param("companyId") Integer companyId,
            @Param("start") Timestamp start,
            @Param("end") Timestamp end
    );

    @Query(
            value = """
        SELECT DATE(a.created_at) AS datedFor, SUM(a.net_total) AS revenue
        FROM test_bookings a
        JOIN patients p ON a.patient_id = p.id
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

    @Query(
            value = """
            SELECT tb FROM TestBookings tb
            JOIN Referrals rf ON tb.collector = rf.associate
            WHERE tb.createdAt BETWEEN :start AND :end AND tb.company.id = :companyId
            """
    )
    Page<TestBookings> getReferredTestBookingsForAssociate(Timestamp start, Timestamp end, Integer companyId, Pageable pageable);

    @Query(
            value = """
            SELECT tb FROM TestBookings tb
            JOIN Referrals rf ON tb.referredByPrimary = rf.doctor
            WHERE tb.createdAt BETWEEN :start AND :end AND tb.company.id = :companyId AND tb.dueAmount = 0
            """
    )
    Page<TestBookings> getReferredTestBookingsForDoctor(Timestamp start, Timestamp end, Integer companyId, Pageable pageable);
}
