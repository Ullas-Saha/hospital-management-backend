package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Parameters;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ParameterRepository extends JpaRepository<Parameters, Integer>, JpaSpecificationExecutor<Parameters> {
    List<Parameters> findBySubDepartment_Id(Integer subDepartment_id);
    List<Parameters> findByCompany(Companies company);
    List<Parameters> findByCompanyAndActive(Companies company, Boolean active);

    boolean existsByParameterName(String parameterName);
}
