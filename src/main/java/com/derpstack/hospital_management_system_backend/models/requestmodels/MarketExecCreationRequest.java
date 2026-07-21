package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MarketExecCreationRequest {
    String name;
    String phone;
    String email;
    String address;
}
