package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.aggregrate.ServiceInfoAggregate;
import com.derpstack.hospital_management_system_backend.dto.mis.businessreport.ServiceInfoReport;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.TestChildren;
import com.derpstack.hospital_management_system_backend.entities.TestRanges;
import com.derpstack.hospital_management_system_backend.entities.Tests;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TestsRepository extends JpaRepository<Tests, Integer>, JpaSpecificationExecutor<Tests> {
    Page<Tests> findByCompany(Companies masterCompany, Pageable pageable);
    Page<Tests> findByCompanyAndActive(Companies masterCompany, Boolean active, Pageable pageable);
    List<Tests> findTestsByDepartment_Id(Integer departmentId);
    @Query("SELECT t FROM Tests t LEFT JOIN TestCharges tr ON tr.tests.id = t.id AND tr.tests.company = t.company WHERE t.active = ?1 AND t.company = ?2 AND tr.id IS NULL")
    Page<Tests> findTestsNotInTestCharges(Boolean active, Companies company, Pageable pageable);

    @Query("SELECT t FROM Tests t LEFT JOIN TestCharges tr ON tr.tests.id = t.id AND tr.tests.company = t.company WHERE t.active = ?1 AND t.company = ?2 AND tr.id IS NOT NULL")
    Page<Tests> findTestsInTestCharges( Boolean active, Companies company, Pageable pageable);



    boolean existsByServiceName(String serviceName);

    @Query(value = """
    SELECT new com.derpstack.hospital_management_system_backend.dto.mis.businessreport.ServiceInfoReport(
    COUNT(t) as totalTests,
        COALESCE(SUM(CASE WHEN tr.active = true THEN 1 ELSE 0 END), 0),
        COALESCE(SUM(CASE WHEN tr.active = false THEN 1 ELSE 0 END), 0),
        COUNT(DISTINCT CASE WHEN tr.id IS NOT NULL THEN t.id END),
        COUNT(DISTINCT CASE WHEN tr.id IS NULL THEN t.id END)
    )
        
    FROM Tests t
    LEFT JOIN TestCharges tr ON tr.tests.id = t.id
    WHERE t.company.id = :companyId
""")
    ServiceInfoAggregate getServiceInfoByCompany(Integer companyId);
    List<Tests> findByIdIn(Collection<Integer> ids);
    Optional<Tests> findByIdAndCompany(Integer id, Companies company);
}
