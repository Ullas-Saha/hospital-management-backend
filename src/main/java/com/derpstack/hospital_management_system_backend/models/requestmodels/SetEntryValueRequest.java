package com.derpstack.hospital_management_system_backend.models.requestmodels;

import lombok.Getter;

import java.sql.Timestamp;

@Getter
public class SetEntryValueRequest {
    String value;
    Integer reportEntryId;
    String impression;

    Boolean hide;

    String remarks;

    Boolean reEntry;

    String reCheckRemarks;

    Timestamp testDate;

    String lowerRange;
    String upperRange;
    String operateSign;
    String operateValue;
    String unitName;
    String testMethod;
    String lowerAlertRange;
    String upperAlertRange;
    String multipleRange;

    String formatValue;
}
