package com.derpstack.hospital_management_system_backend.models.requestmodels;

public record IPDAdmissionCreationRequest(
String admittedByName,
String admittedByPhone,
Integer bedId,
Integer associateId,
Integer providerId,
Integer doctorInChargeFirstId,
Integer doctorInChargeSecondId,
String provisionalDiagnosis,
String priority,
String referredFrom,
String inHouseRemarks,
String remarks,
String foodHabits,
Boolean vip

) {
}
