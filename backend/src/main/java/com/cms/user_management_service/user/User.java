package com.cms.user_management_service.user;

import java.time.Instant;
import java.util.UUID;

public record User(UUID id, String fullName, String email, String passwordHash, Role role, Instant createdAt) { }
