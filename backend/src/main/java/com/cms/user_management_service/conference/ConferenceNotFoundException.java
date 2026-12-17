package com.cms.user_management_service.conference;

public class ConferenceNotFoundException extends RuntimeException {
    public ConferenceNotFoundException() {
        super("Conference not found");
    }
}
