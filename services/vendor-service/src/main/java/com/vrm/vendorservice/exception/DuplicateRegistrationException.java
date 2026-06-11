package com.vrm.vendorservice.exception;

public class DuplicateRegistrationException extends RuntimeException {
    public DuplicateRegistrationException(String message) { super(message); }
}
