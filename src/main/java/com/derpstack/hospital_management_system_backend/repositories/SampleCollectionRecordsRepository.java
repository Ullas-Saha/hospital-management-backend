package com.derpstack.hospital_management_system_backend.repositories;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Patients;
import com.derpstack.hospital_management_system_backend.entities.SampleCollectionRecords;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface SampleCollectionRecordsRepository extends JpaRepository<SampleCollectionRecords, Integer>{
    List<SampleCollectionRecords> findSampleCollectionRecordsByPatient(Patients patient);
    List<SampleCollectionRecords> findSampleCollectionRecordsByCompany(Companies company);
}
