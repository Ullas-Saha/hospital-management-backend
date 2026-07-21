package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class TestChildCreationRequest {
    Integer parentId;
    Integer newChildId;
    Integer oldChildId;
    Integer serialNumber;
}
