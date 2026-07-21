package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

@Getter
public class TestChildChangeRequest {
    Integer parentId;
    Integer newChildId;
    Boolean newChildParameter;
    Integer oldChildId;
    Boolean oldChildParameter;
    Integer serialNumber;
}
