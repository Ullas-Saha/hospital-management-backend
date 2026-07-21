package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TestRangesRepository extends JpaRepository<TestRanges, Integer> {
    List<TestRanges> findTestRangesByTest(Tests test);
    Page<TestRanges> findTestRangesByTestAndActive(Tests test, Boolean active,Pageable pageable);

    @Query("SELECT DISTINCT tr FROM TestRanges tr WHERE tr.test = :test AND tr.ageLowerYear <= :age AND tr.ageUpperYear >= :age AND tr.ageUpperMonth <= :months AND tr.ageUpperMonth >= :months AND tr.ageUpperDays <= :days AND tr.ageUpperDays >= :days")
    Optional<TestRanges> findTestRangesByTestWhereAgeBetweenLowerAgeLimitAndUpperAgeLimit(Tests test, Integer age, Integer months, Integer days);

    @Query("SELECT DISTINCT tr FROM TestRanges tr WHERE tr.test = :test AND tr.ageLowerYear <= :age AND tr.ageUpperYear >= :age")
    List<TestRanges> findByAgeInBetween(Tests test, Integer age);

    @Query("SELECT DISTINCT tr FROM TestRanges tr WHERE tr.test = :test AND tr.ageLowerMonth <= :month AND tr.ageUpperMonth >= :month")
    List<TestRanges> findByMonthInBetween(Tests test, Integer month);

    @Query("SELECT DISTINCT tr FROM TestRanges tr WHERE tr.test = :test AND tr.ageLowerDays <= :day AND tr.ageUpperDays >= :day")
    List<TestRanges> findByDaysInBetween(Tests test, Integer day);

    @Query("SELECT DISTINCT tr FROM TestRanges tr WHERE tr.test = :test AND " +
            "((tr.ageLowerYear < :year OR (tr.ageLowerYear = :year AND tr.ageLowerMonth < :month) OR (tr.ageLowerYear = :year AND tr.ageLowerMonth = :month AND tr.ageLowerDays <= :day)) AND " +
            "(tr.ageUpperYear > :year OR (tr.ageUpperYear = :year AND tr.ageUpperMonth > :month) OR (tr.ageUpperYear = :year AND tr.ageUpperMonth = :month AND tr.ageUpperDays >= :day))) AND (tr.gender = 'BOTH' OR tr.gender= :gender)")
    Optional<TestRanges> findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(Tests test, Integer year, Integer month, Integer day, String gender);

    Boolean existsTestRangesByAgeLowerYearAndAgeUpperYearAndTest(Integer ageLowerYear, Integer ageUpperYear, Tests test);

    List<TestRanges> findByTestAndAgeLowerYearAndAgeLowerMonthAndAgeLowerDaysAndAgeUpperYearAndAgeUpperMonthAndAgeUpperDaysAndGender(Tests test, Integer ageLowerYear, Integer ageLowerMonth, Integer ageLowerDays, Integer ageUpperYear, Integer ageUpperMonth, Integer ageUpperDays, @NotNull String gender);
}
