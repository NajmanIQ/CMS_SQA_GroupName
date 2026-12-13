package com.cms.user_management_service.conference;

public class DuplicateConferenceCodeException extends RuntimeException {
    public DuplicateConferenceCodeException(String code) {
        super("A conference with code " + code + " already exists");
    }
}
