package com.cms.user_management_service.user;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("An account with this email address already exists");
    }
}