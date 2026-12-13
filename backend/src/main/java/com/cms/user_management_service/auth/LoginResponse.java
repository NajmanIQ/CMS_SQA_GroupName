package com.cms.user_management_service.auth;

public record LoginResponse(String token, long expiresInSeconds) { }
