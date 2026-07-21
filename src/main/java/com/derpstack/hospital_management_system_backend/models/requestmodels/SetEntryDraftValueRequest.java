package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.sql.Timestamp;

@Getter
public class SetEntryDraftValueRequest {
    Boolean draft;
    Integer reportEntryId;

}
