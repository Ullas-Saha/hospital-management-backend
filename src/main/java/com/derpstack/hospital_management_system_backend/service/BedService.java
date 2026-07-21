package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.dto.BedDTO;
import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Ward;
import com.derpstack.hospital_management_system_backend.models.requestmodels.BedCreationRequest;
import com.derpstack.hospital_management_system_backend.models.requestmodels.WardCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import lombok.NonNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public interface BedService {
    PaginatedResponse<BedDTO> getAllBeds(Specification<Bed> specification, Integer limit, Integer offset);
    Bed createBed(BedCreationRequest request, @NonNull Integer wardId);
    Bed updateBed(BedCreationRequest request, @NonNull Integer wardId, @NonNull Integer bedId);
    void deleteBed(@NonNull Integer bedId);
}
