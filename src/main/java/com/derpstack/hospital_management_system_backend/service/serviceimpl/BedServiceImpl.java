package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.BedDTO;
import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.Ward;
import com.derpstack.hospital_management_system_backend.models.requestmodels.BedCreationRequest;
import com.derpstack.hospital_management_system_backend.models.responsemodels.PaginatedResponse;
import com.derpstack.hospital_management_system_backend.repositories.BedRepository;
import com.derpstack.hospital_management_system_backend.repositories.WardRepository;
import com.derpstack.hospital_management_system_backend.service.BedService;
import lombok.AccessLevel;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BedServiceImpl implements BedService {

    WardRepository wardRepository;
    BedRepository bedRepository;

    @Override
    public PaginatedResponse<BedDTO> getAllBeds(Specification<Bed> specification, Integer limit, Integer offset) {
        Page<Bed> page = bedRepository.findAll(specification, PageRequest.of(offset, limit));
        return new PaginatedResponse<>(
                page.getTotalPages(),
                page.getTotalElements(),
                page.getNumber(),
                page.getSize(),
                page.getContent().stream().map(BedDTO::from).toList()
        );
    }

    @Override
    public Bed createBed(BedCreationRequest request, @NonNull Integer wardId) {
        Ward ward = wardRepository.findById(wardId).orElseThrow();
        return bedRepository.save(
                Bed.builder()
                        .ward(ward)
                        .isOccupied(false)
                        .active(true)
                        .bedNumber(request.name())
                        .amount(request.amount())
                        .build()
        );
    }

    @Override
    public Bed updateBed(BedCreationRequest request, @NonNull Integer wardId, @NonNull Integer bedId) {
        Bed bed = bedRepository.findById(bedId).orElseThrow();
        Ward ward = wardRepository.findById(wardId).orElseThrow();
        bed.setBedNumber(request.name());
        bed.setAmount(request.amount());
        bed.setWard(ward);

        return bedRepository.save(bed);
    }

    @Override
    public void deleteBed(@NonNull Integer bedId) {
        bedRepository.deleteById(bedId);
    }
}
