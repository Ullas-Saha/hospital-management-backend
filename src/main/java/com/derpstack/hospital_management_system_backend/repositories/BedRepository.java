package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface BedRepository extends JpaRepository<Bed,Integer>, JpaSpecificationExecutor<Bed> {
    List<Bed> findAllByWard_Floor_Company(Companies company);
}
