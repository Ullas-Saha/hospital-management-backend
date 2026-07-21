package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.aggregrate.PaymentModeAggregate;
import com.derpstack.hospital_management_system_backend.aggregrate.PaymentModeTotalProjection;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.PaymentReportDTO;
import com.derpstack.hospital_management_system_backend.entities.TestBookingPayments;
import com.derpstack.hospital_management_system_backend.entities.TestBookings;
import com.derpstack.hospital_management_system_backend.enums.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.List;

public interface TestBookingPaymentsRepository extends JpaRepository<TestBookingPayments, Integer> {
    List<TestBookingPayments> findByTestBooking(TestBookings record);

    @Query("SELECT p.paymentMode AS paymentMode, SUM(p.amount) AS amount " +
            "FROM TestBookingPayments p LEFT JOIN TestBookings tb on p.testBooking.id = tb.id " +
            "WHERE tb.id = :testBookingId AND p.paymentType != :paymentType " +
            "GROUP BY p.paymentMode")
    List<PaymentModeAggregate> findTotalByPaymentMode(Integer testBookingId, @Param("paymentType") PaymentType paymentType);

    @Query("SELECT p.paymentMode AS paymentMode, SUM(p.amount) AS amount " +
            "FROM TestBookingPayments p " +
            "JOIN p.testBooking tb " +
            "JOIN tb.referredByPrimary d " +
            "WHERE d.id = :doctorId AND p.paymentType != :paymentType " +
            "GROUP BY p.paymentMode")
    List<PaymentModeAggregate> findTotalByPaymentModeByDoctor(Integer doctorId, @Param("paymentType") PaymentType paymentType);

    @Query("""
    SELECT p.paymentMode AS paymentMode, SUM(p.amount) AS totalAmount
    FROM TestBookingPayments p
    WHERE p.testBooking.company.id = :companyId AND p.createdAt BETWEEN :start AND :end AND p.paymentType != :paymentType
    GROUP BY p.paymentMode
""")
    List<PaymentModeTotalProjection> findPaymentTotalsByCompany(
            @Param("companyId") Integer companyId,
            @Param("start") Timestamp start,
            @Param("end") Timestamp end,
            @Param("paymentType") PaymentType paymentType
    );

    @Query("""
    SELECT new com.derpstack.hospital_management_system_backend.dto.mis.businessreport.PaymentReportDTO(
        p.amount,
        p.createdAt,
        pat.name,
        pat.regId
    )
    FROM TestBookingPayments p
    JOIN p.testBooking tb
    JOIN tb.patient pat
    WHERE tb.company.id = :companyId AND p.createdAt BETWEEN :startDate AND :endDate AND p.paymentType != :paymentType
    ORDER BY p.createdAt DESC
""")
    List<PaymentReportDTO> findPaymentsBetweenDates(
            @Param("companyId") Integer companyId,
            @Param("startDate") Timestamp startDate,
            @Param("endDate") Timestamp endDate,
            @Param("paymentType") PaymentType paymentType
    );

    @Query("""
    SELECT p
    FROM TestBookingPayments p
    WHERE p.testBooking.company.id = :companyId  AND p.paymentType != :paymentType AND p.createdAt BETWEEN :start AND :end
    ORDER BY p.createdAt DESC
""")
    List<TestBookingPayments> findAllBetweenDates(Integer companyId,Timestamp start, Timestamp end, @Param("paymentType") PaymentType paymentType);

}
