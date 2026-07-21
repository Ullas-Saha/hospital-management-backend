package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.dto.DoctorAssignInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.DoctorApprovals;
import com.derpstack.hospital_management_system_backend.entities.DoctorAssign;
import com.derpstack.hospital_management_system_backend.entities.Signatures;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportDoctorApprovalResponse {
    Integer doctorId;
    String doctorName;
    String speciality;
    String position;
    String regNo;

    List<DoctorAssignInfoDTO> specialities;

    public static ReportDoctorApprovalResponse fromApprovalAndSignature(DoctorApprovals entity, List<DoctorAssign> assigns) {
        return ReportDoctorApprovalResponse.builder()
                .doctorId(entity.getDoctor().getId())
                .doctorName(entity.getDoctor().getCompanyUser().getName())
                .regNo(entity.getDoctor().getRegNo())
                .position(entity.getDoctor().getPosition())
                .specialities(assigns.stream().map(x -> new DoctorAssignInfoDTO(x.getDoctorSpeciality(), x.getDept().getName(), x.getDept().getId())).toList())
                .build();
    }
}
