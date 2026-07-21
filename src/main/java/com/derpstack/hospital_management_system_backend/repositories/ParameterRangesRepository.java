package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.ParameterRanges;
import com.derpstack.hospital_management_system_backend.entities.Parameters;
import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParameterRangesRepository extends JpaRepository<ParameterRanges, Integer> {
    @Query("SELECT tr FROM ParameterRanges tr WHERE tr.parameter = :parameterRange AND tr.ageLowerYear <= :age AND tr.ageUpperYear >= :age")
    Optional<ParameterRanges> findParameterRangesByParameterWhereAgeBetweenLowerAgeLimitAndUpperAgeLimit(ParameterRanges parameterRange, Integer age);

    Page<ParameterRanges> findParameterRangesByParameter(Parameters parameter, Pageable pageable);
    Boolean existsParameterRangesByAgeLowerYearAndAgeUpperYearAndParameter(Integer ageLowerYear, Integer ageUpperYear, Parameters test);
    Page<ParameterRanges> findParameterRangesByParameterAndActive(Parameters parameter, Boolean active, Pageable pageable);

    @Query("SELECT DISTINCT pr FROM ParameterRanges pr WHERE pr.parameter = :parameter AND " +
            "((pr.ageLowerYear < :year OR (pr.ageLowerYear = :year AND pr.ageLowerMonth < :month) OR (pr.ageLowerYear = :year AND pr.ageLowerMonth = :month AND pr.ageLowerDays <= :day)) AND " +
            "(pr.ageUpperYear > :year OR (pr.ageUpperYear = :year AND pr.ageUpperMonth > :month) OR (pr.ageUpperYear = :year AND pr.ageUpperMonth = :month AND pr.ageUpperDays >= :day)))")
    Optional<ParameterRanges> findTestRangesByTestWhereAgeBetweenLowerAndUpperLimit(Parameters parameter, Integer year, Integer month, Integer day);

}