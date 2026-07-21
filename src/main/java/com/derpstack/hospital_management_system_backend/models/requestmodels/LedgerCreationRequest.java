package com.derpstack.hospital_management_system_backend.models.requestmodels;

import com.derpstack.hospital_management_system_backend.enums.LedgerType;

public record LedgerCreationRequest(LedgerType type, String name, Integer groupId) {

}
