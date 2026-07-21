package com.derpstack.hospital_management_system_backend.service;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Ward;
import com.derpstack.hospital_management_system_backend.models.requestmodels.WardCreationRequest;
import lombok.NonNull;

import java.util.List;

public interface WardService {
    List<Ward> getAllWards(Companies company);
    Ward createWard(WardCreationRequest request, @NonNull Integer floorId);
    Ward updateWard(WardCreationRequest request,@NonNull Integer floorId, @NonNull Integer wardId);
    void deleteWard(@NonNull Integer wardId);

}
