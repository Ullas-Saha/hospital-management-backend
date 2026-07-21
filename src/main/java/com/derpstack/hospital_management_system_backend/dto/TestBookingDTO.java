// src/main/java/com/derpstack/hospital_management_system_backend/dto/TestBookingDTO.java
package com.derpstack.hospital_management_system_backend.dto;

import java.util.List;

public record TestBookingDTO(
    Integer testId,
    String testName,
    List<String> bookingIds
) {}
