package com.derpstack.hospital_management_system_backend.exceptions;

public class ActiveAdmissionAlreadyExistsException extends RuntimeException {
    public ActiveAdmissionAlreadyExistsException(String message) {
        super(message);
    }
}
