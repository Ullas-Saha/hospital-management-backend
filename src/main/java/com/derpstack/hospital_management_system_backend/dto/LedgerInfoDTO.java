package com.derpstack.hospital_management_system_backend.dto;

import com.derpstack.hospital_management_system_backend.entities.Ledger;
import com.derpstack.hospital_management_system_backend.entities.LedgerGroup;
import com.derpstack.hospital_management_system_backend.enums.LedgerType;

public record LedgerInfoDTO(
    Integer id,
    String name,
    LedgerType ledgerType,
    LedgerGroupDTO ledgerGroup
) {
    public static LedgerInfoDTO from(Ledger ledger) {
        return new LedgerInfoDTO(
            ledger.getId(),
            ledger.getName(),
            ledger.getType(),
            LedgerGroupDTO.from(ledger.getLedgerGroup())
        );
    }
}
