package com.cms.user_management_service.registration;

public class RegistrationClosedException extends RuntimeException {
    public RegistrationClosedException() {
        super("Registration for this conference is closed");
    }
}
