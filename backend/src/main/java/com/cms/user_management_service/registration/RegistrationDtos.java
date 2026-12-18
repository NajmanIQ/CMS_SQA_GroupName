package com.cms.user_management_service.registration;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public final class RegistrationDtos {

    private RegistrationDtos() { }

    public record RegistrationResponse(
            UUID id,
            UUID conferenceId,
            String conferenceCode,
            String conferenceTitle,
            String venue,
            LocalDate startDate,
            Instant registeredAt
    ) { }

    /** Returned when a registration is created, so the client can show a confirmation message. */
    public record ActionResponse(String message, RegistrationResponse registration) { }
}
