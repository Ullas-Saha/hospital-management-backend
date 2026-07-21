package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Floor;
import com.derpstack.hospital_management_system_backend.entities.Ward;
import com.derpstack.hospital_management_system_backend.models.requestmodels.WardCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.FloorRepository;
import com.derpstack.hospital_management_system_backend.repositories.WardRepository;
import com.derpstack.hospital_management_system_backend.service.WardService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)

public class WardServiceImpl implements WardService {

    FloorRepository floorRepository;
    WardRepository wardRepository;

    @Override
    public List<Ward> getAllWards(Companies company) {
        return wardRepository.findAllByFloor_Company(company);
    }

    @Override
    public Ward createWard(WardCreationRequest request, @NonNull Integer floorId) {
        Floor existingFloor = floorRepository.findById(floorId).orElseThrow();

        Ward newWard = Ward.builder()
                .name(request.name())
                .amount(request.amount())
                .floor(existingFloor)
                .build();
        return wardRepository.save(newWard);
    }

    @Override
    public Ward updateWard(WardCreationRequest request, @NonNull Integer floorId, @NonNull Integer wardId) {
        Floor existingFloor = floorRepository.findById(floorId).orElseThrow();
        Ward ward = wardRepository.findById(wardId).orElseThrow();

        if(request.name()!=null) ward.setName(request.name());
        if(request.amount()!=null) ward.setAmount(request.amount());
        ward.setFloor(existingFloor);


        return wardRepository.save(ward);
    }

    @Override
    public void deleteWard(@NonNull Integer wardId) {
        Ward ward = wardRepository.findById(wardId).orElseThrow();

        wardRepository.delete(ward);
    }

}
