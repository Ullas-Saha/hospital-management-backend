package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.IPDPatients;
import com.derpstack.hospital_management_system_backend.models.requestmodels.IPDPatientCreationRequest;
import lombok.NonNull;

public interface IPDPatientsService {
    IPDPatients getIPDPatient(@NonNull Integer patientId);
    IPDPatients createIPDPatient(IPDPatientCreationRequest request,@NonNull Integer patientId);
    IPDPatients updateIPDPatient(IPDPatientCreationRequest request,@NonNull Integer patientId);

    void deleteIPDPatient();


}
