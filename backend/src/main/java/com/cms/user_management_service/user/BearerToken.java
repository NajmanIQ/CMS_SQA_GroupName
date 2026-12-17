package com.cms.user_management_service.user;

public final class BearerToken {

    private BearerToken() { }

    /** Extracts the token from an "Authorization: Bearer <token>" header, or returns null. */
    public static String fromHeader(String header) {
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }
        String token = header.substring(7).trim();
        return token.isEmpty() ? null : token;
    }
}
