package com.derpstack.hospital_management_system_backend.models.responsemodels;

import com.derpstack.hospital_management_system_backend.dto.DepartmentMinimalInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.DepartmentWithServiceTypeInfoDTO;
import com.derpstack.hospital_management_system_backend.dto.ReceptionTestInfoDTO;
import com.derpstack.hospital_management_system_backend.entities.BookingRecordTests;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ReportDataGroupResponse {
    DepartmentWithServiceTypeInfoDTO department;
    List<ReceptionTestInfoDTO> tests;

    public static List<ReportDataGroupResponse> fromTestBookings(List<BookingRecordTests> recordTests) {
        Map<Integer, List<BookingRecordTests>> groupedByDepartment = recordTests.stream()
                .collect(Collectors.groupingBy(test -> test.getTest().getDepartment().getId()));

        List<ReportDataGroupResponse> responses = new ArrayList<>();

        for (Map.Entry<Integer, List<BookingRecordTests>> entry : groupedByDepartment.entrySet()) {
            List<BookingRecordTests> tests = entry.getValue();

            DepartmentWithServiceTypeInfoDTO departmentInfo = DepartmentWithServiceTypeInfoDTO.fromDepartment(tests.getFirst().getTest().getDepartment(), tests.getFirst().getTest().getServiceType());
            List<ReceptionTestInfoDTO> testInfoDTOs = tests.stream()
                    .map(ReceptionTestInfoDTO::fromTest)
                    .collect(Collectors.toList());

            responses.add(ReportDataGroupResponse.builder().department(departmentInfo).tests(testInfoDTOs).build());
        }

        return responses;
    }
}
