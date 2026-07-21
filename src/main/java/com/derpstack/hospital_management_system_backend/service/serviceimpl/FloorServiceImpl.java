package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.entities.Companies;
import com.derpstack.hospital_management_system_backend.entities.Floor;
import com.derpstack.hospital_management_system_backend.models.requestmodels.FloorCreationRequest;
import com.derpstack.hospital_management_system_backend.repositories.FloorRepository;
import com.derpstack.hospital_management_system_backend.service.FloorService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FloorServiceImpl implements FloorService {

    FloorRepository floorRepository;

    @Override
    public List<Floor> getAllFloors(Companies company) {
        return floorRepository.findAllByCompany(company);
    }


    @Override
    public Floor createFloor(FloorCreationRequest request, @NonNull Companies company) {
        Floor floor = Floor.builder()
                .company(company)
                .name(request.name())
                .build();

        return floorRepository.save(floor);
    }

    @Override
    public Floor updateFloor(FloorCreationRequest request, @NonNull Integer floorId) {
        Floor existingFloor = floorRepository.findById(floorId).orElseThrow();
        if (request.name() != null) existingFloor.setName(request.name());

        return floorRepository.save(existingFloor);
    }

    @Override
    public void deleteFloor(@NonNull Integer floorId) {
        Floor floor = floorRepository.findById(floorId).orElseThrow();
        floorRepository.delete(floor);
    }
}
