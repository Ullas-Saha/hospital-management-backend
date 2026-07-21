package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.IPDService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface IPDServiceRepository extends JpaRepository<IPDService, Integer> {
    Page<IPDService> findAllByCategory_Company(Companies company, Pageable pageable);
    List<IPDService> findByIdIn(Collection<Integer> ids);
}
