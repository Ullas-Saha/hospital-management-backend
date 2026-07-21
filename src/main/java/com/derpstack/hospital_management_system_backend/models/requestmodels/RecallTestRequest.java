package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.util.List;

@Getter
public class RecallTestRequest {
    List<Integer> bookingRecordTestIds;
}
