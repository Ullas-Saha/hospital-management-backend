package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.aggregrate.TestDueProjection;
import com.derpstack.hospital_management_system_backend.entities.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TestBookingTestsRepository extends JpaRepository<TestBookingTests, Integer> {
    List<TestBookingTests> findTestBookingTestsByTestBooking(TestBookings testBooking);
    void deleteTestBookingTestsByTestBookingAndTest(TestBookings testBooking, Tests test);
    List<TestBookingTests> findTestBookingTestsByTestBookingAndTestPackage(TestBookings testBooking, TestPackage testPackage);
    Optional<TestBookingTests> findByTestBookingAndTest(TestBookings testBooking, Tests test);

    @Query("""
    SELECT
        t.serviceName AS testName,
        d AS department,
        tbt.payable AS due
    FROM TestBookingTests tbt
    JOIN tbt.test t
    JOIN t.department d
    WHERE d.owner.id = :companyId AND tbt.testBooking.bookedFor BETWEEN :start AND :end
    ORDER BY tbt.createdAt DESC
""")
    List<TestDueProjection> findTestDuesBetween(@Param("companyId") Integer companyId,@Param("start") Timestamp start, @Param("end") Timestamp end);

    List<TestBookingTests> findTestBookingTestsByTestBookingIn(Collection<TestBookings> testBookings);

    List<TestBookingTests> findByTest_Department_Parent_NameAndTestBooking_CompanyAndCreatedAtBetween(String testDepartmentParentName, Companies testBookingCompany, Timestamp createdAtAfter, Timestamp createdAtBefore);
}
