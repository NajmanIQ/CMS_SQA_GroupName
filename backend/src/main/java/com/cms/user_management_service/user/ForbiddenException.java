package com.cms.user_management_service.user;

/** The user is logged in but does not have the role needed for this action (HTTP 403). */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException() {
        super("You do not have permission to perform this action");
    }
}
