package com.cms.user_management_service.conference;

/** Thrown when an update would move a conference's start date into the past (BUG-03). */
public class PastStartDateException extends RuntimeException {

    public PastStartDateException() {
        super("Start date cannot be in the past");
    }
}
