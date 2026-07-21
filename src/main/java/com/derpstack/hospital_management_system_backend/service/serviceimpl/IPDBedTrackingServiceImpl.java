package com.derpstack.hospital_management_system_backend.service.serviceimpl;

import com.derpstack.hospital_management_system_backend.dto.BedBookingTrackingDTO;
import com.derpstack.hospital_management_system_backend.entities.Bed;
import com.derpstack.hospital_management_system_backend.entities.BedBookingTracking;
import com.derpstack.hospital_management_system_backend.entities.IPDAdmission;
import com.derpstack.hospital_management_system_backend.repositories.BedBookingTrackingRepository;
import com.derpstack.hospital_management_system_backend.repositories.BedRepository;
import com.derpstack.hospital_management_system_backend.repositories.IPDAdmissionRepository;
import com.derpstack.hospital_management_system_backend.service.IPDBedTrackingService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class IPDBedTrackingServiceImpl implements IPDBedTrackingService {
    BedBookingTrackingRepository bedBookingTrackingRepository;
    IPDAdmissionRepository ipdAdmissionRepository;
    BedRepository bedRepository;
    @Override
    public List<BedBookingTrackingDTO> getAllBedTrackingRecords(Integer ipdAdmissionId) {
        return bedBookingTrackingRepository.findByIpdAdmission_Id(ipdAdmissionId)
                .stream().map(BedBookingTrackingDTO::from).toList();
    }

    @Override
    public BedBookingTrackingDTO createBedTrackingRecord(Integer ipdAdmissionId, Integer bedId, String reason) {
        IPDAdmission admission = ipdAdmissionRepository.findById(ipdAdmissionId).orElseThrow();
        Bed bed = bedRepository.findById(bedId).orElseThrow();
        List<BedBookingTracking> existingRecords = bedBookingTrackingRepository.findByIpdAdmission_Id(ipdAdmissionId, Sort.by("createdAt").ascending());
        BedBookingTracking latestRecord = existingRecords.isEmpty() ? null : existingRecords.getLast();
        if (latestRecord != null) {
            latestRecord.setActive(false);
            Bed recordBed = latestRecord.getBed();
            recordBed.setIsOccupied(false);
            bedRepository.save(recordBed);
            bedBookingTrackingRepository.save(latestRecord);
        }
        bed.setIsOccupied(true);
        bed = bedRepository.save(bed);
        BedBookingTracking newRecord = BedBookingTracking.builder()
                .ipdAdmission(admission)
                .bed(bed)
                .reason(reason)
                .active(true)
                .build();
        BedBookingTracking savedRecord = bedBookingTrackingRepository.save(newRecord);

        admission.setBed(savedRecord.getBed());
        ipdAdmissionRepository.save(admission);
        return BedBookingTrackingDTO.from(savedRecord);
    }
}
