package com.cms.user_management_service.registration;

public class DuplicateRegistrationException extends RuntimeException {
    public DuplicateRegistrationException() {
        super("You are already registered for this conference");
    }
}
