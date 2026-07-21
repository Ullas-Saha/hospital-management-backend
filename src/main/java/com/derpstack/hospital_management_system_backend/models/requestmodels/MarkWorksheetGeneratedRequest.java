package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class MarkWorksheetGeneratedRequest {
    Boolean generated;
    Integer testId;
}
