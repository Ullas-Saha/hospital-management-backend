package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Floor;
import com.derpstack.hospital_management_system_backend.models.requestmodels.FloorCreationRequest;
import lombok.NonNull;

import java.util.List;

public interface FloorService {
    List<Floor> getAllFloors (Companies company);
    Floor createFloor(FloorCreationRequest request, @NonNull Companies company);
    Floor updateFloor(FloorCreationRequest request, @NonNull Integer floorId);

    void deleteFloor(@NonNull Integer floorId);
}
