package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;

public record LedgerGroupDTO(
        Integer id,
        String name
) {
    public static LedgerGroupDTO from(LedgerGroup ledgerGroup) {
        return new LedgerGroupDTO(ledgerGroup.getId(), ledgerGroup.getName());
    }
}
