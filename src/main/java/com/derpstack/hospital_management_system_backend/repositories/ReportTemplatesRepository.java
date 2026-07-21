package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.ReportTemplates;
import com.derpstack.hospital_management_system_backend.enums.ReportTemplateType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReportTemplatesRepository extends JpaRepository<ReportTemplates, Integer> {
    Optional<ReportTemplates> findByCompanyAndTemplateType(Companies company, ReportTemplateType templateType);

    boolean existsByCompanyAndTemplateType(Companies company, ReportTemplateType templateType);
}
