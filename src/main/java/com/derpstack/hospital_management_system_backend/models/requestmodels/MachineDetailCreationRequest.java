package com.derpstack.hospital_management_system_backend.models.requestmodels;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MachineDetailCreationRequest {
    String name;
    String unit;
    String requiredTime;
}
